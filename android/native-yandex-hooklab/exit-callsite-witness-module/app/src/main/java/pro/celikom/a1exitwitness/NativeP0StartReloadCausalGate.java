package pro.celikom.a1exitwitness;

/**
 * P0: a Start reselect is source-level positive only if the NEW publisher
 * callback led to a NEW exact FileInfo request, accepted CELIKOM DTO patch,
 * first-open of that very signed URL and selection of a fresh source.
 * A Stop-era cached original FileInfo, UI flag or merely a verified grant
 * can never pass. This does not claim that a handset emitted audible MP3.
 */
final class NativeP0StartReloadCausalGate {
    private NativeP0StartReloadCausalGate() {}

    static String verdict(boolean ownerEnabled,boolean ownerEpochMatches,
            boolean selectedSongMatches,boolean callbackSeen,
            boolean newFileInfoRequestSeen,boolean dtoPatched,
            boolean signedUrlFirstOpened,boolean freshCurrentSourceSelected) {
        if(!ownerEnabled || !ownerEpochMatches)
            return "OWNER_DISABLED_OR_CHANGED";
        if(!selectedSongMatches)return "SELECTED_SONG_CHANGED";
        if(!callbackSeen)return "RESELECT_CALLBACK_NOT_OBSERVED";
        if(!newFileInfoRequestSeen)return "CACHED_ORIGINAL_FILEINFO_NOT_REFRESHED";
        if(!dtoPatched)return "NEW_SIGNED_DTO_PATCH_NOT_OBSERVED";
        if(!signedUrlFirstOpened)return "SIGNED_URL_FIRST_OPEN_NOT_OBSERVED";
        if(!freshCurrentSourceSelected)return "FRESH_CURRENT_SOURCE_NOT_SELECTED";
        return "FRESH_SIGNED_SOURCE_CHAIN_VERIFIED";
    }
}
