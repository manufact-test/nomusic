using System.Buffers;
using System.Diagnostics;
using System.Net;
using System.Net.Http.Headers;
using System.Security.Cryptography;
using System.Text.RegularExpressions;
using Celikom.NativeInstaller;

[assembly: System.Runtime.CompilerServices.InternalsVisibleTo("Celikom.Companion.Tests")]

namespace Celikom.Companion;

public enum StableUpdateDownloadPurpose
{
    UpdatePackage,
    RecoveryPackage
}

public sealed record StableUpdateDownloadProgress(
    Version Version,
    long BytesReceived,
    long TotalBytes,
    StableUpdateDownloadPurpose Purpose)
{
    public int Percent => TotalBytes <= 0 ? 0 :
        (int)Math.Clamp(BytesReceived * 100 / TotalBytes, 0, 100);
}

/// <summary>
/// W155: verified staging for the single production stable updater.
/// Production activation remains fail-closed until a release build embeds
/// the approved P-256 public key and official feed origin.
/// </summary>
public static class StableUpdatePackageStager
{
    public sealed record VerifiedInstaller(
        string Path, Version Version, long Sequence, string Sha256);

    private const long MaxBytes = 125_000_000;
    private static readonly Regex Sha256Pattern = new(
        "^[a-fA-F0-9]{64}$", RegexOptions.Compiled | RegexOptions.CultureInvariant);

    /// <summary>
    /// Network stage is only an untrusted download until the pinned P-256
    /// manifest signature, package SHA-256, PE metadata and bytes are verified.
    /// Caller must supply a release produced by verified signed-manifest parsing.
    /// </summary>
    public static async Task<VerifiedInstaller> FetchVerifiedAsync(
        StableUpdateManifestVerifier.VerifiedRelease release,
        CancellationToken cancellationToken = default,
        IProgress<StableUpdateDownloadProgress>? progress = null,
        StableUpdateDownloadPurpose purpose = StableUpdateDownloadPurpose.UpdatePackage)
    {
        if (!OperatingSystem.IsWindows())
            throw new IOException("STABLE_UPDATE_WINDOWS_ONLY");
        RequirePayloadIdentity(release);

        // Verify every CELIKOM/Windows/StableUpdates ancestor before creating
        // a persistent resumable partial file or a staging folder.
        EnsurePendingDirectory();
        var root = Path.Combine(
            Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
            "CELIKOM", "Windows", "StableUpdates");

        // No redirects, cookies or credentials. ResponseHeadersRead bounds
        // only the wait for headers here; body reads have a separate idle
        // deadline, so a slow but progressing VPN transfer can keep going.
        using var handler = new HttpClientHandler
        {
            AllowAutoRedirect = false,
            UseCookies = false,
            UseDefaultCredentials = false
        };
        using var client = new HttpClient(handler) { Timeout = TimeSpan.FromSeconds(75) };
        var downloaded = await DownloadUntrustedAsync(
            release, root, client, cancellationToken, progress, purpose);
        try
        {
            VerifyInstaller(downloaded, release);
            return new VerifiedInstaller(downloaded, release.Version,
                release.Sequence, release.Sha256);
        }
        catch
        {
            CleanupStage(downloaded);
            throw;
        }
    }

    /// <summary>
    /// Downloads or reuses the exact authenticated package in a durable,
    /// user-scoped pending cache. The manifest is re-fetched and verified on
    /// every scheduler pass; the cached EXE is always rechecked before reuse.
    /// </summary>
    public static async Task<VerifiedInstaller> FetchOrReusePendingAsync(
        StableUpdateManifestVerifier.VerifiedRelease release,
        CancellationToken cancellationToken = default,
        IProgress<StableUpdateDownloadProgress>? progress = null)
    {
        EnsurePendingDirectory();
        var pendingRoot = PendingRoot;
        var pendingPath = GetPendingPackagePath(pendingRoot, release);

        if (File.Exists(pendingPath))
        {
            try
            {
                VerifyInstaller(pendingPath, release);
                CleanupPendingPackages(pendingPath);
                return new VerifiedInstaller(pendingPath, release.Version,
                    release.Sequence, release.Sha256);
            }
            catch
            {
                TryDeletePendingFile(pendingPath);
            }
        }

        // Failed/paused transfers retain only a .part file whose identity is
        // bound to this exact signed version, sequence and SHA-256. The next
        // attempt resumes with HTTP Range and re-hashes the complete image.
        var downloaded = await FetchVerifiedAsync(
            release, cancellationToken, progress,
            StableUpdateDownloadPurpose.UpdatePackage);
        try
        {
            EnsurePendingDirectory();
            File.Move(downloaded.Path, pendingPath, overwrite: true);
            VerifyInstaller(pendingPath, release);
            CleanupPendingPackages(pendingPath);
            return new VerifiedInstaller(pendingPath, release.Version,
                release.Sequence, release.Sha256);
        }
        catch
        {
            TryDeletePendingFile(pendingPath);
            throw;
        }
        finally
        {
            CleanupVerifiedStage(downloaded);
        }
    }

    public static bool HasPendingPackage()
    {
        try
        {
            return Directory.Exists(PendingRoot) &&
                !File.GetAttributes(PendingRoot).HasFlag(FileAttributes.ReparsePoint) &&
                Directory.EnumerateFiles(PendingRoot, "CELIKOM-*.exe").Any();
        }
        catch { return false; }
    }

    internal static VerifiedInstaller? TryReusePending(StableUpdateManifestVerifier.VerifiedRelease release)
    {
        EnsurePendingDirectory();
        var path = GetPendingPackagePath(PendingRoot, release);
        if (!File.Exists(path)) return null;
        try
        {
            VerifyInstaller(path, release);
            return new VerifiedInstaller(path, release.Version, release.Sequence, release.Sha256);
        }
        catch { TryDeletePendingFile(path); return null; }
    }

    internal static string GetPendingPackagePath(
        string root, StableUpdateManifestVerifier.VerifiedRelease release)
    {
        var sha256 = release?.Sha256 ?? "";
        if (string.IsNullOrWhiteSpace(root) || release is null ||
            release.Version.Major < 0 || release.Version.Minor < 0 ||
            release.Version.Build < 0 || release.Sequence <= 0 ||
            !Sha256Pattern.IsMatch(sha256))
            throw new IOException("STABLE_UPDATE_PENDING_IDENTITY_INVALID");

        var name = $"CELIKOM-{release.Version.ToString(3)}-{release.Sequence}-" +
            sha256.ToLowerInvariant() + ".exe";
        return Path.Combine(Path.GetFullPath(root), name);
    }

    internal static string GetPartialDownloadPath(
        string root, StableUpdateManifestVerifier.VerifiedRelease release) =>
        Path.ChangeExtension(GetPendingPackagePath(root, release), ".part");

    private static void CleanupPartialDownloads()
    {
        try
        {
            var root = Path.Combine(
                Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
                "CELIKOM", "Windows", "StableUpdates");
            CleanupPartialDownloads(root, null);
        }
        catch { /* Partial cleanup never blocks a valid signed update check. */ }
    }

    private static void CleanupPartialDownloads(string root, string? keepPath)
    {
        try
        {
            if (!Directory.Exists(root) ||
                File.GetAttributes(root).HasFlag(FileAttributes.ReparsePoint))
                return;
            var keep = string.IsNullOrWhiteSpace(keepPath) ? "" : Path.GetFullPath(keepPath);
            foreach (var file in Directory.EnumerateFiles(
                root, "CELIKOM-*.part", SearchOption.TopDirectoryOnly))
            {
                if (keep.Length > 0 &&
                    string.Equals(Path.GetFullPath(file), keep,
                        StringComparison.OrdinalIgnoreCase))
                    continue;
                TryDeletePendingFile(file);
            }
        }
        catch { /* A partial file is never executable and never trusted. */ }
    }

    private static long GetPartialLength(string path, long expectedSize)
    {
        if (!File.Exists(path)) return 0;
        try
        {
            var attributes = File.GetAttributes(path);
            if (attributes.HasFlag(FileAttributes.ReparsePoint))
            {
                File.Delete(path);
                return 0;
            }
            var length = new FileInfo(path).Length;
            if (length > expectedSize)
            {
                File.Delete(path);
                return 0;
            }
            return length;
        }
        catch
        {
            TryDeletePendingFile(path);
            return 0;
        }
    }

    private static void ReportProgress(
        IProgress<StableUpdateDownloadProgress>? progress,
        StableUpdateManifestVerifier.VerifiedRelease release,
        long received, StableUpdateDownloadPurpose purpose) =>
        progress?.Report(new StableUpdateDownloadProgress(
            release.Version, received, release.PackageSize, purpose));

    /// <summary>Remove stale cached update packages after an authenticated no-update result.</summary>
    public static void CleanupPendingPackages()
    {
        CleanupPendingPackages(null);
        CleanupPartialDownloads();
    }

    private static void CleanupPendingPackages(string? keepPath)
    {
        try
        {
            var root = PendingRoot;
            if (!Directory.Exists(root) ||
                File.GetAttributes(root).HasFlag(FileAttributes.ReparsePoint))
                return;
            var keep = string.IsNullOrWhiteSpace(keepPath)
                ? "" : Path.GetFullPath(keepPath);
            foreach (var file in Directory.EnumerateFiles(
                root, "CELIKOM-*.exe", SearchOption.TopDirectoryOnly))
            {
                if (keep.Length > 0 &&
                    string.Equals(Path.GetFullPath(file), keep,
                        StringComparison.OrdinalIgnoreCase))
                    continue;
                TryDeletePendingFile(file);
            }
        }
        catch { /* Cache cleanup must never turn a valid update into a launch. */ }
    }

    internal static void CleanupStagedPackage(VerifiedInstaller installer)
    {
        if (installer is null) return;
        try
        {
            var root = Path.GetFullPath(PendingRoot) + Path.DirectorySeparatorChar;
            var path = Path.GetFullPath(installer.Path);
            if (path.StartsWith(root, StringComparison.OrdinalIgnoreCase))
            {
                TryDeletePendingFile(path);
                return;
            }
        }
        catch { }
        CleanupStage(installer.Path);
    }

    private static string PendingRoot => Path.Combine(
        Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
        "CELIKOM", "Windows", "StableUpdates", "Pending");

    private static void EnsurePendingDirectory()
    {
        var local = Environment.GetFolderPath(
            Environment.SpecialFolder.LocalApplicationData);
        if (string.IsNullOrWhiteSpace(local))
            throw new IOException("STABLE_UPDATE_LOCAL_DATA_ROOT_MISSING");
        var current = Path.GetFullPath(local);
        foreach (var segment in new[] { "CELIKOM", "Windows", "StableUpdates", "Pending" })
        {
            current = Path.Combine(current, segment);
            Directory.CreateDirectory(current);
            if (File.GetAttributes(current).HasFlag(FileAttributes.ReparsePoint))
                throw new IOException("STABLE_UPDATE_PENDING_REPARSE_POINT");
        }
    }

    private static void TryDeletePendingFile(string path)
    {
        try
        {
            if (File.Exists(path))
                File.Delete(path); // Also removes a file reparse point itself, never its target.
        }
        catch { }
    }

    /// <summary>
    /// Recheck immediately before any eventual installer launch. Never trust
    /// a staged path just because it passed at an earlier moment.
    /// </summary>
    public static void VerifyInstaller(
        string stagedPath, StableUpdateManifestVerifier.VerifiedRelease release)
    {
        if (!OperatingSystem.IsWindows())
            throw new IOException("STABLE_UPDATE_WINDOWS_ONLY");
        VerifyInstallerCore(stagedPath, release, path =>
        {
            var meta = FileVersionInfo.GetVersionInfo(path);
            return (meta.FileVersion, meta.CompanyName, meta.ProductName);
        });
    }

    // The signed P-256 manifest authenticates the exact package bytes. PE
    // metadata is an additional product/version guard, not a publisher claim.
    internal static void VerifyInstallerCore(
        string stagedPath, StableUpdateManifestVerifier.VerifiedRelease release,
        Func<string, (string? FileVersion, string? CompanyName, string? ProductName)> readIdentity)
    {
        ArgumentNullException.ThrowIfNull(readIdentity);
        if (release is null)
            throw new IOException("STABLE_UPDATE_RELEASE_INVALID");
        RequirePayloadIdentity(release);
        if (!File.Exists(stagedPath))
            throw new IOException("STABLE_UPDATE_FILE_MISSING");

        var file = new FileInfo(stagedPath);
        if (file.Attributes.HasFlag(FileAttributes.ReparsePoint) ||
            !string.Equals(file.Extension, ".exe", StringComparison.OrdinalIgnoreCase) ||
            file.Length != release.PackageSize ||
            file.Length is < 10_000 or > MaxBytes)
            throw new IOException("STABLE_UPDATE_SIZE_INVALID");

        var expectedHash = DecodeExpectedHash(release.Sha256);
        using (var stream = new FileStream(stagedPath, FileMode.Open,
            FileAccess.Read, FileShare.Read, 65536, FileOptions.SequentialScan))
        {
            var actualHash = SHA256.HashData(stream);
            if (!CryptographicOperations.FixedTimeEquals(expectedHash, actualHash))
                throw new IOException("STABLE_UPDATE_SHA256_MISMATCH");
        }

        var meta = readIdentity(stagedPath);
        if (!Version.TryParse(meta.FileVersion?.Trim(), out var version) ||
            !SameVersion(version, release.Version) ||
            !string.Equals(meta.CompanyName?.Trim(), "CELIKOM", StringComparison.Ordinal) ||
            !string.Equals(meta.ProductName?.Trim(), "CELIKOM", StringComparison.Ordinal))
            throw new IOException("STABLE_UPDATE_PE_IDENTITY_INVALID");
    }

    /// <summary>
    /// Internal testable downloader. Its return value is UNTRUSTED; never run
    /// the file without VerifyInstaller. Incomplete transfers retain a
    /// version/hash-bound partial file for a later verified HTTP Range retry.
    /// </summary>
    internal static async Task<string> DownloadUntrustedAsync(
        StableUpdateManifestVerifier.VerifiedRelease release, string root,
        HttpClient client, CancellationToken cancellationToken = default,
        IProgress<StableUpdateDownloadProgress>? progress = null,
        StableUpdateDownloadPurpose purpose = StableUpdateDownloadPurpose.UpdatePackage)
    {
        if (release is null || release.PackageUri is null ||
            release.PackageUri.Scheme != Uri.UriSchemeHttps ||
            release.PackageUri.UserInfo.Length != 0 ||
            release.PackageUri.Query.Length != 0 ||
            release.PackageUri.Fragment.Length != 0 ||
            release.PackageSize is < 10_000 or > MaxBytes)
            throw new IOException("STABLE_UPDATE_PACKAGE_INVALID");

        var expectedHash = DecodeExpectedHash(release.Sha256);
        Directory.CreateDirectory(root);
        if (File.GetAttributes(root).HasFlag(FileAttributes.ReparsePoint))
            throw new IOException("STABLE_UPDATE_STAGE_ROOT_REPARSE_POINT");

        var partialPath = GetPartialDownloadPath(root, release);
        CleanupPartialDownloads(root, partialPath);
        var offset = GetPartialLength(partialPath, release.PackageSize);
        if (offset > 0 && offset < release.PackageSize)
            DiagnosticLog.Record("STABLE_UPDATE_DOWNLOAD_RESUMED");
        var stagingDir = Path.Combine(root, Guid.NewGuid().ToString("N"));
        Directory.CreateDirectory(stagingDir);
        if (File.GetAttributes(stagingDir).HasFlag(FileAttributes.ReparsePoint))
            throw new IOException("STABLE_UPDATE_STAGE_DIRECTORY_REPARSE_POINT");
        var output = Path.Combine(stagingDir, "CELIKOM-stable.exe");

        try
        {
            // A complete partial left by a process exit is still untrusted
            // until the exact signed package digest matches.
            if (offset == release.PackageSize)
            {
                byte[] actual;
                using (var complete = new FileStream(partialPath, FileMode.Open,
                    FileAccess.Read, FileShare.Read, 65536, FileOptions.SequentialScan))
                    actual = SHA256.HashData(complete);
                // Windows forbids renaming/deleting a file while its read handle
                // lacks FileShare.Delete. Close it before either operation; the
                // caller still verifies the moved package before trusting it.
                if (CryptographicOperations.FixedTimeEquals(expectedHash, actual))
                {
                    File.Move(partialPath, output);
                    ReportProgress(progress, release, release.PackageSize, purpose);
                    return output;
                }
                TryDeletePendingFile(partialPath);
                offset = 0;
            }

            ReportProgress(progress, release, offset, purpose);
            using var request = new HttpRequestMessage(HttpMethod.Get, release.PackageUri);
            if (offset > 0)
                request.Headers.Range = new RangeHeaderValue(offset, null);

            using var response = await client.SendAsync(request,
                HttpCompletionOption.ResponseHeadersRead, cancellationToken);
            if (response.RequestMessage?.RequestUri != release.PackageUri)
                throw new IOException("STABLE_UPDATE_HTTP_INVALID");

            var append = false;
            long expectedResponseBytes;
            if (response.StatusCode == HttpStatusCode.PartialContent)
            {
                var range = response.Content.Headers.ContentRange;
                if (offset <= 0 || range is null ||
                    !string.Equals(range.Unit, "bytes", StringComparison.OrdinalIgnoreCase) ||
                    range.From != offset || range.To != release.PackageSize - 1 ||
                    range.Length != release.PackageSize)
                {
                    TryDeletePendingFile(partialPath);
                    throw new IOException("STABLE_UPDATE_RANGE_INVALID");
                }
                append = true;
                expectedResponseBytes = release.PackageSize - offset;
            }
            else if (response.StatusCode == HttpStatusCode.OK)
            {
                expectedResponseBytes = release.PackageSize;
                if (offset > 0)
                {
                    // The origin may not support Range. A full 200 response is
                    // safe, but it must replace rather than append to the part.
                    offset = 0;
                    ReportProgress(progress, release, 0, purpose);
                }
            }
            else
                throw new IOException("STABLE_UPDATE_HTTP_INVALID");

            if (response.Content.Headers.ContentLength is long contentLength &&
                contentLength != expectedResponseBytes)
            {
                if (append) TryDeletePendingFile(partialPath);
                throw new IOException("STABLE_UPDATE_HTTP_INVALID");
            }

            await using var input = await response.Content.ReadAsStreamAsync(cancellationToken);
            using var hasher = IncrementalHash.CreateHash(HashAlgorithmName.SHA256);
            if (append)
            {
                // Re-hash the retained prefix before appending. A partial file
                // is never trusted just because its filename matches.
                using var prefix = new FileStream(partialPath, FileMode.Open,
                    FileAccess.Read, FileShare.Read, 65536,
                    FileOptions.Asynchronous | FileOptions.SequentialScan);
                if (prefix.Length != offset)
                {
                    TryDeletePendingFile(partialPath);
                    throw new IOException("STABLE_UPDATE_PARTIAL_LENGTH_CHANGED");
                }
                var prefixBuffer = ArrayPool<byte>.Shared.Rent(64 * 1024);
                try
                {
                    int prefixRead;
                    while ((prefixRead = await prefix.ReadAsync(
                        prefixBuffer.AsMemory(0, 64 * 1024), cancellationToken)) > 0)
                        hasher.AppendData(prefixBuffer.AsSpan(0, prefixRead));
                }
                finally { ArrayPool<byte>.Shared.Return(prefixBuffer, clearArray: true); }
            }

            await using (var file = new FileStream(partialPath,
                append ? FileMode.Append : FileMode.Create,
                FileAccess.Write, FileShare.None, 65536, FileOptions.Asynchronous))
            {
                long total = offset;
                long lastReported = offset;
                var buffer = ArrayPool<byte>.Shared.Rent(64 * 1024);
                using var idleTimeout = CancellationTokenSource.CreateLinkedTokenSource(
                    cancellationToken);
                try
                {
                    int read;
                    while (true)
                    {
                        // Slow but progressing VPN transfers remain valid.
                        // Only a genuinely idle socket is stopped; the part is
                        // retained and the next retry resumes from its byte count.
                        idleTimeout.CancelAfter(TimeSpan.FromSeconds(75));
                        try
                        {
                            read = await input.ReadAsync(
                                buffer.AsMemory(0, 64 * 1024), idleTimeout.Token);
                        }
                        catch (OperationCanceledException) when (
                            !cancellationToken.IsCancellationRequested)
                        {
                            DiagnosticLog.Record("STABLE_UPDATE_DOWNLOAD_STALLED");
                            throw new IOException("STABLE_UPDATE_DOWNLOAD_STALLED");
                        }

                        if (read == 0) break;
                        total += read;
                        if (total > release.PackageSize)
                        {
                            TryDeletePendingFile(partialPath);
                            throw new IOException("STABLE_UPDATE_OVERSIZE");
                        }
                        await file.WriteAsync(buffer.AsMemory(0, read), cancellationToken);
                        hasher.AppendData(buffer.AsSpan(0, read));
                        if (total - lastReported >= 512 * 1024 ||
                            total == release.PackageSize)
                        {
                            ReportProgress(progress, release, total, purpose);
                            lastReported = total;
                        }
                    }

                    if (total != release.PackageSize)
                        throw new IOException("STABLE_UPDATE_DOWNLOAD_INCOMPLETE");
                    if (!CryptographicOperations.FixedTimeEquals(
                        expectedHash, hasher.GetHashAndReset()))
                    {
                        TryDeletePendingFile(partialPath);
                        throw new IOException("STABLE_UPDATE_HASH_MISMATCH");
                    }

                    await file.FlushAsync(cancellationToken);
                    file.Flush(flushToDisk: true);
                }
                finally { ArrayPool<byte>.Shared.Return(buffer, clearArray: true); }
            }

            File.Move(partialPath, output);
            ReportProgress(progress, release, release.PackageSize, purpose);
            return output;
        }
        catch
        {
            try { Directory.Delete(stagingDir, recursive: true); }
            catch { /* A failed transfer never becomes an executable. */ }
            if (!cancellationToken.IsCancellationRequested)
                DiagnosticLog.Record("STABLE_UPDATE_DOWNLOAD_FAILED");
            throw;
        }
    }

    private static void RequirePayloadIdentity(
        StableUpdateManifestVerifier.VerifiedRelease release)
    {
        if (!Sha256Pattern.IsMatch(release.ApplicationSha256 ?? "") ||
            !Sha256Pattern.IsMatch(release.NativeHostSha256 ?? "") ||
            !Sha256Pattern.IsMatch(release.RendererSha256 ?? "") ||
            !Sha256Pattern.IsMatch(release.SupervisorSha256 ?? ""))
            throw new IOException("STABLE_UPDATE_PAYLOAD_IDENTITY_MISSING");
    }

    private static byte[] DecodeExpectedHash(string sha256)
    {
        if (sha256 is null || !Sha256Pattern.IsMatch(sha256))
            throw new IOException("STABLE_UPDATE_SHA256_INVALID");
        return Convert.FromHexString(sha256);
    }

    private static bool SameVersion(Version a, Version b) =>
        a.Major == b.Major && a.Minor == b.Minor &&
        a.Build == b.Build && Math.Max(a.Revision, 0) == Math.Max(b.Revision, 0);

    internal static void CleanupVerifiedStage(VerifiedInstaller installer)
    {
        if (installer is not null) CleanupStage(installer.Path);
    }

    private static void CleanupStage(string path)
    {
        try
        {
            var folder = Path.GetDirectoryName(path);
            if (folder != null && Directory.Exists(folder))
                Directory.Delete(folder, recursive: true);
        }
        catch { /* Failed trust check is terminal regardless of cleanup. */ }
    }
}

/// <summary>
/// Most conservative possible no-playback-interruption gate: an active
/// Yandex process, connected bridge, unknown playback state or concurrent
/// install always defers the update. No automated launch uses this yet.
/// </summary>
public static class StableUpdateInstallSafety
{
    // Feed checks and verified package downloads are background work. Only
    // the final installer launch is gated by the live Yandex/playback state.
    public static bool CanDownload(bool installerBusy) => !installerBusy;

    public static bool CanInstall(
        bool bridgeEnabled, bool yandexProcessRunning,
        bool playbackStateKnown, bool installerBusy) =>
        !bridgeEnabled && !yandexProcessRunning && playbackStateKnown && !installerBusy;
}
