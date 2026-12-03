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
}
