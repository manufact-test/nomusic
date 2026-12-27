using Celikom.Companion;

internal static class CurrentSourcePresentationTests
{
    public static void Run(Action<bool, string> test)
    {
        foreach (var presence in new[] { "none", "requested", "reviewed", "pending", "approved", "checking", "error" })
        {
            test(CompactPlaybackPresentation.CurrentSourceMessage(true, true, false,
                "ORIGINAL", "PLAYING", "NATIVE_ORIGINAL_SOURCE_VERIFIED", presence) == "Играет оригинал",
                "W229 contribution state never decorates the verified original footer");
            test(CompactPlaybackPresentation.CurrentSourceMessage(true, true, false,
                "UNKNOWN", "PLAYING", "NATIVE_CONNECTED", presence) == "",
                "W229 contribution state alone cannot identify the playing source");
        }
        test(CompactPlaybackPresentation.CurrentSourceMessage(true, true, false,
            "ACTIVE_REPLACEMENT", "PLAYING", "NATIVE_SOURCE_VERIFIED", "approved") ==
            CompactPlaybackPresentation.ActiveVersionMessage,
            "W229 verified current replacement retains its playing label");
        foreach (var status in new[] { "NATIVE_MAPPING_ACCEPTED", "SDK_MAPPING_ACCEPTED", "NATIVE_CONNECTED" })
            test(CompactPlaybackPresentation.CurrentSourceMessage(true, true, false,
                "ACTIVE_REPLACEMENT", "PLAYING", status, "approved") == "",
                "W229 available/mapped/prefetched replacement is never called playing");
        foreach (var state in new[] { "PAUSED", "STOPPED", "UNKNOWN" })
            test(CompactPlaybackPresentation.CurrentSourceMessage(true, true, false,
                "ACTIVE_REPLACEMENT", state, "NATIVE_SOURCE_VERIFIED", "approved") == "" &&
                CompactPlaybackPresentation.CurrentSourceMessage(true, true, false,
                "ORIGINAL", state, "NATIVE_ORIGINAL_SOURCE_VERIFIED", "requested") == "",
                "W229 pause and stop do not revive an old playing source");
        test(CompactPlaybackPresentation.CurrentSourceMessage(true, false, false,
            "ACTIVE_REPLACEMENT", "PLAYING", "NATIVE_SOURCE_VERIFIED", "approved") == "" &&
            CompactPlaybackPresentation.CurrentSourceMessage(true, true, true,
            "ORIGINAL", "PLAYING", "NATIVE_ORIGINAL_SOURCE_VERIFIED", "none") == "" &&
            CompactPlaybackPresentation.CurrentSourceMessage(false, true, false,
            "ACTIVE_REPLACEMENT", "PLAYING", "NATIVE_SOURCE_VERIFIED", "approved") == "",
            "W229 stale/disconnected/disabled player cannot show an active source");
        test(CompactContributionMemory.BlockTitle("requested") == "Версия предложена" &&
            CompactContributionMemory.BlockTitle("pending") == "Версия уже на проверке" &&
            CompactContributionMemory.BlockTitle("approved") == "Версия уже доступна",
            "W229 contribution panels retain their existing statuses");
    }
}
