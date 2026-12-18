namespace Celikom.Companion;

/// <summary>
/// A configured bridge may stay enabled while Yandex is closed. That alone
/// must not force the owner to press Stop before an update. A running Yandex
/// process or a fresh native heartbeat still blocks installation.
/// </summary>
internal static class StableUpdateInstallContextPolicy
{
    internal static bool BridgeBlocksInstall(
        bool bridgeEnabled, bool yandexRunning, bool nativeHeartbeatFresh) =>
        nativeHeartbeatFresh || bridgeEnabled && yandexRunning;

    // When Yandex is not running, there is no active playback to interrupt.
    // Vendor compatibility is NOT a prerequisite for updating CELIKOM itself:
    // an unknown/changed vendor may be the reason this app update is needed.
    // The caller independently requires no fresh native heartbeat and no
    // installer activity. Process-probe failures are treated as Yandex running.
    // Retain the native-state input so regression tests exercise unknown state.
    internal static bool PlaybackStateKnown(bool yandexRunning, bool nativeStateKnown) =>
        !yandexRunning;
}
