using System.Diagnostics;
using System.IO.Pipes;
using System.Security.Cryptography;
using System.Runtime.InteropServices;
using Microsoft.Win32.SafeHandles;

namespace Celikom.Companion;

/// <summary>
/// Same-user, transaction-scoped readiness handshake between the GUI and the
/// independent rollback Supervisor. The helper signals only after it has read
/// and validated the DPAPI journal, production trust and its own manifest-verified image.
/// </summary>
public static class StableUpdateSupervisorHandshake
{
    private const byte ReadyMarker = 0xA7;
    private const string PipePrefix = "celikom-update-supervisor-ready-";

    public static string GetPipeName(Guid transaction)
    {
        if (transaction == Guid.Empty)
            throw new ArgumentException("Supervisor transaction is required.", nameof(transaction));
        return PipePrefix + transaction.ToString("N");
    }

    public static NamedPipeServerStream CreateServer(Guid transaction) =>
        new(GetPipeName(transaction), PipeDirection.In, 1,
            PipeTransmissionMode.Byte,
            PipeOptions.Asynchronous | PipeOptions.CurrentUserOnly,
            1, 1);

    public static async Task<bool> WaitForReadyAsync(
        NamedPipeServerStream server, int expectedClientProcessId,
        CancellationToken cancellationToken)
    {
        ArgumentNullException.ThrowIfNull(server);
        if (expectedClientProcessId <= 0) return false;
        await server.WaitForConnectionAsync(cancellationToken).ConfigureAwait(false);
        // CurrentUserOnly prevents cross-user access; the PID check also
        // prevents another process in the same Windows account from spoofing
        // the READY byte before the launched Supervisor connects.
        if (!GetNamedPipeClientProcessId(server.SafePipeHandle, out var clientProcessId) ||
            clientProcessId != (uint)expectedClientProcessId)
            return false;
        var marker = new byte[1];
        var read = await server.ReadAsync(marker.AsMemory(0, 1), cancellationToken)
            .ConfigureAwait(false);
        return read == 1 && marker[0] == ReadyMarker;
    }

    [DllImport("kernel32.dll", SetLastError = true)]
    private static extern bool GetNamedPipeClientProcessId(
        SafePipeHandle pipe, out uint clientProcessId);

    public static async Task<bool> SignalReadyAsync(
        Guid transaction, CancellationToken cancellationToken)
    {
        if (transaction == Guid.Empty) return false;
        await using var client = new NamedPipeClientStream(
            ".", GetPipeName(transaction), PipeDirection.Out, PipeOptions.Asynchronous);
        await client.ConnectAsync(5000, cancellationToken).ConfigureAwait(false);
        var marker = new[] { ReadyMarker };
        await client.WriteAsync(marker.AsMemory(), cancellationToken).ConfigureAwait(false);
        await client.FlushAsync(cancellationToken).ConfigureAwait(false);
        return true;
    }
}

/// <summary>
/// Launches the previously installed, manifest-verified Supervisor from the immutable
/// transaction snapshot so Inno Setup can replace the installed helper file.
/// The update installer must never run unless this process acknowledges READY.
/// </summary>
public static class StableUpdateSupervisorLauncher
{
    private const string SupervisorFileName = "CELIKOM.UpdateSupervisor.exe";

    // The target helper is independently hash-bound to the signed journal.
    // It may only confirm health, never replace the previous rollback supervisor.
    public static void StartTargetHealthConfirmation()
    {
        if (!OperatingSystem.IsWindows() ||
            !StableUpdateTrustConfiguration.TryGetProduction(out var trust) || trust is null)
            return;
        try
        {
            var record = StableUpdateRollbackJournal.ReadSnapshot(StableUpdateRollbackJournal.DefaultPrivateRoot);
            if (record.State is not (StableUpdateRollbackJournal.Phase.InstallerStarted or
                    StableUpdateRollbackJournal.Phase.NewAppObserved) ||
                record.RollbackAttempts != 0 ||
                !string.Equals(record.ManifestPublicKeySha256, trust.ManifestPublicKeySha256,
                    StringComparison.Ordinal) ||
                !Version.TryParse(record.TargetVersion, out var version) ||
                version != AppUpdateManager.RunningVersion ||
                DateTimeOffset.UtcNow.ToUnixTimeSeconds() >= record.DeadlineUnix)
                return;
            var installed = StableUpdateBootstrapper.InstalledPayloadPaths.CurrentProcess();
            using var image = StableUpdatePayloadVerifier.OpenVerifiedSupervisorImage(
                installed.Supervisor, record.TargetSupervisorSha256);
            var info = new ProcessStartInfo(installed.Supervisor)
            {
                UseShellExecute = false,
                CreateNoWindow = true,
                WorkingDirectory = Path.GetDirectoryName(installed.Supervisor)!
            };
            info.ArgumentList.Add("--confirm-target");
            info.ArgumentList.Add(record.Id.ToString("N"));
            using var process = Process.Start(info);
            if (process is null) DiagnosticLog.Record("SUPERVISOR_TARGET_CONFIRM_UNAVAILABLE");
        }
        catch (Exception e) when (e is IOException or UnauthorizedAccessException or
            System.Security.Cryptography.CryptographicException or InvalidOperationException or
            ArgumentException or System.ComponentModel.Win32Exception)
        {
            DiagnosticLog.Record("SUPERVISOR_TARGET_CONFIRM_UNAVAILABLE");
        }
    }

    public static async Task<bool> StartAsync(
        StableUpdateRollbackJournal.Record record,
        CancellationToken cancellationToken = default)
    {
        if (!OperatingSystem.IsWindows() ||
            !StableUpdateTrustConfiguration.TryGetProduction(out var trust) ||
            trust is null ||
            record.Schema != 3 || record.Id == Guid.Empty ||
            record.State != StableUpdateRollbackJournal.Phase.Prepared ||
            record.RollbackAttempts != 0 ||
            !ValidSha(record.PreviousSupervisorSha256) ||
            !ValidSha(record.TargetSupervisorSha256) ||
            !ValidSha(record.ManifestPublicKeySha256) ||
            !string.Equals(record.ManifestPublicKeySha256, trust.ManifestPublicKeySha256,
                StringComparison.OrdinalIgnoreCase))
            return false;

        Process? process = null;
        try
        {
            var local = Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData);
            var installRoot = Path.Combine(local, "Programs", "CELIKOM");
            var installedSupervisor = Path.Combine(installRoot, SupervisorFileName);
            if (!StableUpdatePayloadVerifier.MatchesSupervisorImage(
                    installedSupervisor, record.PreviousSupervisorSha256))
                return false;

            var snapshotDirectory = StableUpdateRollbackJournal.GetSnapshotDirectory(
                StableUpdateRollbackJournal.DefaultPrivateRoot, record.Id);
            if (!Directory.Exists(snapshotDirectory) ||
                (File.GetAttributes(snapshotDirectory) & FileAttributes.ReparsePoint) != 0)
                return false;

            var snapshotSupervisor = Path.Combine(snapshotDirectory, SupervisorFileName);
            if (!File.Exists(snapshotSupervisor))
                File.Copy(installedSupervisor, snapshotSupervisor, overwrite: false);

            // Keep the final verified image open with write/delete sharing
            // denied until Windows has created the exact Supervisor process.
            using var supervisorImage =
                StableUpdatePayloadVerifier.OpenVerifiedSupervisorImage(
                    snapshotSupervisor, record.PreviousSupervisorSha256);

            await using var server = StableUpdateSupervisorHandshake.CreateServer(record.Id);
            var startInfo = new ProcessStartInfo(snapshotSupervisor)
            {
                UseShellExecute = false,
                CreateNoWindow = true,
                WorkingDirectory = snapshotDirectory
            };
            startInfo.ArgumentList.Add("--supervise");
            startInfo.ArgumentList.Add(record.Id.ToString("N"));
            process = Process.Start(startInfo);
            if (process is null) return false;

            using var timeout = CancellationTokenSource.CreateLinkedTokenSource(cancellationToken);
            timeout.CancelAfter(TimeSpan.FromSeconds(8));
            var ready = await StableUpdateSupervisorHandshake.WaitForReadyAsync(
                server, process.Id, timeout.Token).ConfigureAwait(false);
            if (!ready || process.HasExited)
            {
                TryStop(process);
                return false;
            }
            return true;
        }
        catch (OperationCanceledException) when (!cancellationToken.IsCancellationRequested)
        {
            if (process is not null) TryStop(process);
            return false;
        }
        catch (Exception e) when (e is IOException or UnauthorizedAccessException or
            System.ComponentModel.Win32Exception or InvalidOperationException or
            ArgumentException or NotSupportedException or CryptographicException)
        {
            if (process is not null) TryStop(process);
            return false;
        }
        catch
        {
            if (process is not null) TryStop(process);
            if (cancellationToken.IsCancellationRequested) throw;
            return false;
        }
        finally
        {
            process?.Dispose();
        }
    }

    private static bool ValidSha(string? value) =>
        value is { Length: 64 } && value.All(Uri.IsHexDigit);

    private static void TryStop(Process process)
    {
        try
        {
            if (!process.HasExited) process.Kill(entireProcessTree: true);
        }
        catch (Exception e) when (e is InvalidOperationException or
            System.ComponentModel.Win32Exception or NotSupportedException) { }
    }
}
