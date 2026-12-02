namespace Celikom.Companion;

/// <summary>
/// Keeps the Start button and its event handler on the same eligibility rule.
/// In particular, a pending first connection must not accept duplicate clicks.
/// </summary>
public static class PlaybackStartGate
{
    // Auto-resume after Windows sign-in must never run from a manual foreground launch.
    public static bool CanBackgroundAutoResume(bool startedInBackground) => startedInBackground;

    public static bool CanAcceptStart(
        bool bridgeStarted,
        bool integrationBusy,
        bool updatingApplication,
        bool compactStarting,
        bool switchAvailable,
        bool bridgeEnabled,
        bool closing,
        bool recoveryPending = false) =>
        bridgeStarted &&
        !integrationBusy &&
        !updatingApplication &&
        !compactStarting &&
        !closing &&
        !recoveryPending &&
        (!switchAvailable || !bridgeEnabled);
}
