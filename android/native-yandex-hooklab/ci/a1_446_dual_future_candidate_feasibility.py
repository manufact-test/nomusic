#!/usr/bin/env python3
"""A1-446: read-only current wiring inspection for dual future candidates.

A future original source and an approved CELIKOM candidate are *possibilities*,
not two simultaneous players. This audit deliberately does not claim that a
publisher Edition, selected future holder or unconsumed first-open is proven.
No private signed input or runtime files are modified.
"""
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parents[1]
HOOK = (ROOT / "exit-callsite-witness-module" / "app" / "src"
        / "main" / "java" / "pro" / "celikom" / "a1exitwitness")
APP = (ROOT / "app" / "src" / "main" / "java"
       / "pro" / "celikom" / "yandex" / "nativehooklab")
AUTHORIZED = ROOT / "authorized-integration" / "src"


def read_sources():
    paths = {
        "owner": HOOK / "NativeOwnerControlPlane.java",
        "live_child": HOOK / "Native120LiveChildFactory120.java",
        "join": HOOK / "PublisherFileInfoRevisionJoin.java",
        "fileinfo_hook": HOOK / "ExitCallsiteWitness.java",
        "fileinfo_revision": HOOK / "NativeCurrentSong.java",
        "issuer": HOOK / "NativeEarlySourceLifecycleBridge.java",
        "store": APP / "Native120OwnerApprovedFileStore.java",
        "first_open": AUTHORIZED / "CelikomOriginalFB0Factory120.java",
        "deferred": APP / "NativeDeferredDataSourceFactory.java",
        "source_adapter": APP / "Native120SourceFirstAdapter.java",
    }
    return {key: path.read_text(encoding="utf-8") for key, path in paths.items()}


def region(source, start, end):
    before, found, rest = source.partition(start)
    if not found:
        raise ValueError("A1_446_REQUIRED_METHOD_OR_REGION_MISSING")
    return rest.split(end, 1)[0]


def evaluate_contracts(sources):
    owner = sources["owner"]
    live_child = sources["live_child"]
    store = sources["store"]
    join = sources["join"]
    hook = sources["fileinfo_hook"]
    revision = sources["fileinfo_revision"]
    issuer = sources["issuer"]
    first = sources["first_open"]
    deferred = sources["deferred"]
    adapter = sources["source_adapter"]
    stop = region(owner, "void stop() {", "private synchronized String access")
    clear_warm = region(owner, "private void clearWarmPrefetchState() {",
                        "void warmFromPublisherTrackId(")
    original_request = region(hook,
        "rememberFileInfoRequestTrackId(Object value) {",
        "private static") if False else hook.split(
            "rememberFileInfoRequestTrackId(Object value) {", 1)[1][:3800]
    start = region(owner, "void start(Status callback) {", "void stop() {")
    download = region(store, "public boolean download(", "public Native120SourceFirstAdapter.LiveSelection")
    accepts = region(store, "private boolean accepts(", "private static String hashFromEtag")
    child_download = region(live_child, "static String downloadApprovedFile(", "static void invalidate(")
    future_publisher_join = region(join, "static String evaluate(", "static boolean hasExactMediaItemWitness(")
    return {
        "original_stop_keeps_player_running": (
            "Current native decoder/source is not rewritten mid-song." in stop
            and "Player.stop(" not in stop
            and "seekTo(" not in stop),
        "stop_clears_prefetch_and_issuer_bridge": (
            "epoch.incrementAndGet();" in stop
            and "clearWarmPrefetchState();" in stop
            and "bridge.stopForAuthenticatedOwner();" in stop
            and "Native120LiveChildFactory120.invalidate();" in stop),
        "start_clears_prefetch": "clearWarmPrefetchState();" in start,
        "stop_clears_signed_fileinfo_grants": (
            "fileInfoGrantCache.clear();" in clear_warm
            and "fileInfoGrantRevisions.clear();" in clear_warm),
        "fileinfo_request_explicit_future_proof_missing": (
            "This FileInfo proxy boundary has no exact next-song prefetch provenance." in original_request
            and "capturedAtMs,false);" in original_request),
        "scaffold_has_unwired_explicit_next_prefetch_join": (
            "claimForNextMetadata(" in revision
            and "claimForNextMetadata(" not in hook),
        "file_store_single_ready_slot": (
            "private Ready ready;" in store
            and "ready=new Ready(" in store
            and "if(ready!=null)" in download),
        "store_admission_requires_live_current": (
            "current(selected,live)" in accepts
            and "selected.same(live.current())" in store),
        "store_revokes_asset_on_invalidate": (
            "Ready old=ready;ready=null;" in store
            and "if(old!=null)delete(old.file);" in store),
        "fileinfo_prefetch_not_treated_as_current_selection": (
            "if(request.prefetchProven)return PREFETCH;" in future_publisher_join),
        "live_child_current_period_only": (
            "certifiedCurrentQueueAtFirstOpen(" in live_child
            and "exactCurrentOriginalMediaItemForPeriod(" in live_child
            and "originalPeriodCandidateForFactoryFirstOpen(" in live_child),
        "live_child_download_requires_current_period": (
            "certifiedCurrentQueueAtFirstOpen(" in child_download
            and "exactCurrentOriginalMediaItemForPeriod(" in child_download),
        "issuer_provenance_mint_has_no_installed_caller": (
            issuer.count("onCertifiedOriginalSourceWithDuration(") == 1
            and "certifiedPublisherSource=new CertifiedPublisherSource(" in issuer),
        "one_source_chosen_at_first_open_scaffold": (
            "createWithVerifiedSourceSelector(" in deferred
            and "sourceAtFirstOpen.select(" in deferred
            and "return atFirstOpen(" in first),
        "source_adapter_rejects_unsigned_alternative": (
            "approvedSignedAsset(approved,expected)" in adapter
            and "return invoke(make,originalFactory);" in adapter),
        "source_adapter_signed_120_abi_requires_class_backing": (
            "NATIVE120_CLASS_BACKED_LISTENER_SOURCE_REQUIRED" in adapter),
    }


REQUIRED = (
    "original_stop_keeps_player_running",
    "stop_clears_prefetch_and_issuer_bridge",
    "start_clears_prefetch",
    "stop_clears_signed_fileinfo_grants",
    "fileinfo_request_explicit_future_proof_missing",
    "scaffold_has_unwired_explicit_next_prefetch_join",
    "file_store_single_ready_slot",
    "store_admission_requires_live_current",
    "store_revokes_asset_on_invalidate",
    "fileinfo_prefetch_not_treated_as_current_selection",
    "live_child_current_period_only",
    "live_child_download_requires_current_period",
    "issuer_provenance_mint_has_no_installed_caller",
    "one_source_chosen_at_first_open_scaffold",
    "source_adapter_rejects_unsigned_alternative",
    "source_adapter_signed_120_abi_requires_class_backing",
)


def decide(contracts):
    if set(contracts) != set(REQUIRED):
        raise ValueError("A1_446_SOURCE_CONTRACT_SCHEMA_CHANGED")
    if not all(contracts.values()):
        raise ValueError("A1_446_EXISTING_SOURCE_CONTRACT_CHANGED")
    # This proves existing wiring cannot stage a future alternative; it does
    # NOT prove that a new independently certified future slot is impossible.
    return {
        "verdict": "A1_446_EXISTING_CURRENT_ONLY_PATH_NOT_DUAL_FUTURE_READY",
        "contract_checks_passed": len(contracts),
        "stop_preserves_current_audible_song": True,
        "current_file_store_does_not_survive_stop_as_future_ready_asset": True,
        "signed_original_prefetch_is_not_selected_current_period_proof": True,
        "current_fileinfo_hook_cannot_identify_future_at_capture": True,
        "current_source_first_adapter_has_single_choice_before_first_open": True,
        "publisher_future_album_edition_proven": False,
        "exact_future_source_selection_proven": False,
        "two_independently_staged_future_candidates_proven": False,
        "safe_class_backed_first_open_in_production_proven": False,
        "variant_two_fully_ruled_out": False,
        "ready_for_phone_test": False,
        "ready_for_main_branch_audio_change": False,
        "runtime_or_apk_modified": False,
        "publisher_private_data_exported": False,
        "next_gates": [
            "publisher_issuer_future_track_album_edition_session",
            "future_child_source_unopened_and_distinct_from_current",
            "stop_independent_signed_candidate_storage_and_stale_revoke",
            "class_backed_one_of_two_selection_before_first_open",
        ],
    }


if __name__ == "__main__":
    print("A1_446_DUAL_FUTURE_CANDIDATE=" +
          json.dumps(decide(evaluate_contracts(read_sources())),
                     separators=(",", ":"), sort_keys=True))
