namespace Celikom.Companion;

internal enum StableUpdateUiState
{
    Idle,
    Checking,
    Downloading,
    PreparingRecovery,
    Latest,
    Ready,
    Failed,
    InstallBlocked,
    InstallWaitingForBridgeIdle,
    InstallUnavailable,
    Installing
}

internal static class StableUpdateUiPresentation
{
    internal static string ActionCaption(StableUpdateUiState state) => state switch
    {
        StableUpdateUiState.Idle or StableUpdateUiState.Latest => "Проверить обновления",
        StableUpdateUiState.Checking or StableUpdateUiState.Downloading or
            StableUpdateUiState.PreparingRecovery => "Проверяем…",
        StableUpdateUiState.Ready or StableUpdateUiState.InstallBlocked or
            StableUpdateUiState.InstallWaitingForBridgeIdle or
            StableUpdateUiState.InstallUnavailable => "Установить обновление",
        StableUpdateUiState.Failed => "Повторить загрузку",
        StableUpdateUiState.Installing => "Устанавливаем…",
        _ => "Проверить обновления"
    };

    internal static bool ActionEnabled(StableUpdateUiState state) =>
        state is StableUpdateUiState.Idle or StableUpdateUiState.Latest or
            StableUpdateUiState.Ready or StableUpdateUiState.Failed or
            StableUpdateUiState.InstallBlocked or
            StableUpdateUiState.InstallWaitingForBridgeIdle or
            StableUpdateUiState.InstallUnavailable;

    internal static bool ActionRequestsInstall(StableUpdateUiState state) =>
        state is StableUpdateUiState.Ready or StableUpdateUiState.InstallBlocked or
            StableUpdateUiState.InstallWaitingForBridgeIdle or
            StableUpdateUiState.InstallUnavailable;

    internal static bool ShowsProgress(StableUpdateUiState state, long totalBytes) =>
        totalBytes > 0 &&
        state is (StableUpdateUiState.Downloading or
            StableUpdateUiState.PreparingRecovery or StableUpdateUiState.Failed);

    internal static string Status(StableUpdateUiState state, Version? version = null) =>
        state switch
        {
            StableUpdateUiState.Idle =>
                "Проверьте наличие новой версии CELIKOM.",
            StableUpdateUiState.Checking =>
                "Проверяем обновления…",
            StableUpdateUiState.Downloading =>
                $"Доступна версия {version?.ToString(3) ?? "новая версия"}. Скачиваем в фоне…",
            StableUpdateUiState.PreparingRecovery =>
                "Подготавливаем резервную копию для безопасной установки…",
            StableUpdateUiState.Latest =>
                "У вас установлена последняя версия.",
            StableUpdateUiState.Ready =>
                $"Обновление {version?.ToString(3) ?? ""} загружено. Можно установить.",
            StableUpdateUiState.Failed =>
                "Не удалось загрузить обновление. Попробуйте ещё раз.",
            StableUpdateUiState.InstallBlocked =>
                "Закройте Яндекс Музыку и попробуйте ещё раз.",
            StableUpdateUiState.InstallWaitingForBridgeIdle =>
                "Яндекс Музыка закрыта. Дождитесь завершения соединения CELIKOM и попробуйте ещё раз.",
            StableUpdateUiState.InstallUnavailable =>
                "Не удалось проверить, что CELIKOM готов к обновлению. Попробуйте ещё раз.",
            StableUpdateUiState.Installing =>
                "Запускаем установку…",
            _ => "Проверьте наличие новой версии CELIKOM."
        };
}
