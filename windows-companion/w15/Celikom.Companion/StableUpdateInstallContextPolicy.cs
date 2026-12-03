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
        bridgeEnabled && (yandexRunning || nativeHeartbeatFresh);

    // When Yandex is not running, there is no active playback to interrupt.
    // The independent native-state probe must still be known before install.
    internal static bool PlaybackStateKnown(bool yandexRunning, bool nativeStateKnown) =>
        !yandexRunning && nativeStateKnown;
}
