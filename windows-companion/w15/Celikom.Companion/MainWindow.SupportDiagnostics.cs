namespace Celikom.Companion;

public sealed partial class MainWindow
{
    private object CaptureSupportUpdates()
    {
        UpdateDeliveryJournal.Entry[] entries;
        try { entries = CurrentDeliveryJournal()?.Snapshot() ?? []; }
        catch { entries = []; }
        var app = entries.Where(e => e.Kind == "celikom").OrderByDescending(e => e.UpdatedAt).FirstOrDefault();
        var vendor = entries.Where(e => e.Kind == "yandex").OrderByDescending(e => e.UpdatedAt).FirstOrDefault();
        return new {
            celikom = new { state = _stableUpdateUiState.ToString(),
                targetVersion = SupportDiagnosticVersions.Safe(_stableUpdateTargetVersion?.ToString(3)),
                downloadedBytes = Math.Clamp(_stableUpdateDownloadedBytes, 0, 125000000),
                totalBytes = Math.Clamp(_stableUpdateTotalBytes, 0, 125000000),
                deliveryStage = app?.Stage ?? "unknown", lastError = app?.LastFailure ?? "" },
            yandex = new { targetVersion = SupportDiagnosticVersions.Safe(_latestVendorVersion ?? _yandexUpdateStatus?.VendorVersion),
                state = _yandexUpdateStatus?.State ?? "unknown",
                reasonCode = _yandexUpdateStatus?.ReasonCode ?? "",
                fetchFailed = _yandexUpdateStatusFetchFailed,
                statusAgeSeconds = _yandexUpdateStatus is null ? (int?)null :
                    (int)Math.Clamp((DateTimeOffset.UtcNow - _yandexUpdateStatus.UpdatedAt).TotalSeconds, 0, 604800),
                deliveryStage = vendor?.Stage ?? "unknown", lastError = vendor?.LastFailure ?? "" }
        };
    }
}
