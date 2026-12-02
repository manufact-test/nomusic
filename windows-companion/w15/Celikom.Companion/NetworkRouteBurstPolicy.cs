namespace Celikom.Companion;

/// <summary>
/// A VPN switch can emit delayed address notifications while Windows settles
/// several adapters. Coalesce hints without interrupting playback or
/// cancelling an already-running fresh entitlement check.
/// </summary>
public static class NetworkRouteBurstPolicy
{
    public static readonly TimeSpan RouteBurstWindow = TimeSpan.FromSeconds(8);
    public static readonly TimeSpan RecheckQuietPeriod = TimeSpan.FromSeconds(3);

    public static int NextEpoch(int previous) =>
        previous == int.MaxValue ? 1 : previous + 1;

    public static bool ShouldCancelOldRequest(bool validationInProgress) => !validationInProgress;

    public static bool Latest(int scheduledEpoch, int currentEpoch) =>
        scheduledEpoch == currentEpoch;

    public static bool SameBurst(DateTimeOffset now, DateTimeOffset previousRouteAt) =>
        previousRouteAt != DateTimeOffset.MinValue && now >= previousRouteAt &&
        now - previousRouteAt < RouteBurstWindow;

    // A real quiet period begins after the LATEST adapter notification,
    // not the first signal in the same VPN burst.
    public static TimeSpan RemainingQuietPeriod(DateTimeOffset now, DateTimeOffset latestChange)
    {
        if (latestChange == DateTimeOffset.MinValue || now < latestChange)
            return RecheckQuietPeriod;
        var elapsed = now - latestChange;
        return elapsed >= RecheckQuietPeriod ? TimeSpan.Zero : RecheckQuietPeriod - elapsed;
    }

    public static bool LogDue(DateTimeOffset now, DateTimeOffset previousLoggedAt) =>
        previousLoggedAt == DateTimeOffset.MinValue ||
        now - previousLoggedAt >= TimeSpan.FromMilliseconds(1400);
}
