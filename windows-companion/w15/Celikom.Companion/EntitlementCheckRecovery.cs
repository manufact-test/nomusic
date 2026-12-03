using System.Net;
using System.Text.Json;

namespace Celikom.Companion;

/// <summary>
/// A failed network entitlement preview never grants music access. Keep an
/// already-active bridge during a transient read-only preview failure; only a
/// fresh, explicit server denial or invalid local session closes access.
/// </summary>
public static class EntitlementCheckRecovery
{
    public static bool IsTransient(Exception exception) =>
        exception is HttpRequestException or TaskCanceledException or TimeoutException ||
        exception is ApiFailure failure &&
        (failure.HttpStatus == (int)HttpStatusCode.RequestTimeout ||
         failure.HttpStatus == (int)HttpStatusCode.TooManyRequests ||
         failure.HttpStatus is >= 500 and <= 599 ||
         // Captive portals/VPN gateways sometimes return HTML or redirect
         // instead of the CELIKOM JSON contract. Never authorize from it,
         // but recheck automatically after the route becomes healthy again.
         failure.Category is "INVALID_API_JSON" or "REDIRECT_FORBIDDEN");

    public static string FailureCode(Exception failure) => failure switch
    {
        ApiFailure { HttpStatus: 401 } => "ACTIVE_ENTITLEMENT_DENIED_401",
        ApiFailure { HttpStatus: 403 } => "ACTIVE_ENTITLEMENT_DENIED_403",
        ApiFailure { HttpStatus: 408 } => "ACTIVE_ENTITLEMENT_TIMEOUT",
        ApiFailure { HttpStatus: 429 } => "ACTIVE_ENTITLEMENT_RATE_LIMITED",
        ApiFailure { HttpStatus: >= 500 and <= 599 } => "ACTIVE_ENTITLEMENT_SERVER_ERROR",
        ApiFailure { Category: "INVALID_API_JSON" } => "ACTIVE_ENTITLEMENT_BAD_RESPONSE",
        ApiFailure { Category: "REDIRECT_FORBIDDEN" } => "ACTIVE_ENTITLEMENT_ROUTE_REDIRECT",
        TaskCanceledException => "ACTIVE_ENTITLEMENT_TIMEOUT",
        TimeoutException => "ACTIVE_ENTITLEMENT_TIMEOUT",
        HttpRequestException => "ACTIVE_ENTITLEMENT_NETWORK_ERROR",
        _ => "ACTIVE_ENTITLEMENT_UNKNOWN_FAILURE"
    };

    // Only the immediate post-route validation uses a short deadline.
    // A successful authenticated response clears the route hint, restoring
    // ordinary request timing; suspended recovery remains bounded and read-only.
    public static readonly TimeSpan RouteWindow = TimeSpan.FromSeconds(8);
    public static readonly TimeSpan QuickRecheckTimeout = TimeSpan.FromSeconds(5);

    public static bool FastRouteCheck(bool suspendedForNetwork, DateTimeOffset now,
        DateTimeOffset lastRouteChanged) =>
        suspendedForNetwork ||
        (lastRouteChanged != DateTimeOffset.MinValue &&
         now >= lastRouteChanged && now - lastRouteChanged <= RouteWindow);

    // While recovering each read-only check is bounded; healthy playback
    // stays on the original 15-second cadence.
    public static int PollIntervalMs(bool suspendedForNetwork) =>
        suspendedForNetwork ? 3_000 : 15_000;

    // A transient entitlement preview failure may hold an already-running
    // bridge only while the same UI session remains current (checked by caller)
    // and the installed native module is active and matches this application.
    // This never grants access: Resolve and every audio request remain server-authorized.
    public static bool ShouldKeepBridgeEnabled(bool bridgeEnabled, bool transientFailure,
        bool nativeModuleActive, bool nativeModuleMatchesApplication) =>
        bridgeEnabled && transientFailure && nativeModuleActive &&
        nativeModuleMatchesApplication;

    public static bool MayResume(bool pendingRecovery, bool loggedIn,
        bool nativeModuleActive, bool nativeModuleMatchesApplication,
        JsonElement freshEntitlement, DateTimeOffset now) =>
        pendingRecovery && loggedIn && nativeModuleActive &&
        nativeModuleMatchesApplication &&
        PlaybackEntitlement.Allowed(freshEntitlement, now);
}
