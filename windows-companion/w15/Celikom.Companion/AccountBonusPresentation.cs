using System.Text.Json;
using System.Text.RegularExpressions;

namespace Celikom.Companion;

/// <summary>Displays server-owned balances without reconstructing historical awards.</summary>
public sealed record AccountBonusView(string Songs, string Friends, string Total);

public static class AccountBonusPresentation
{
    public static AccountBonusView Build(JsonElement rewards)
    {
        var contributions = Count(rewards, "earned_contributions");
        var earned = Count(rewards, "earned_discount_percent");
        var available = Count(rewards, "available_discount_percent");
        var carry = Count(rewards, "carried_discount_percent");
        if (available > 20) throw new FormatException("Invalid song bonus cap");
        var songs = Rows("За одобренные песни", earned, available, carry)
            + "\nСрок скидки начнётся с оплаты.";
        if (contributions == 0) songs += "\nЗагрузите версию песни — бонус появится после одобрения.";
        // Missing optional fields mean an older service, never a confirmed zero balance.
        if (!rewards.TryGetProperty("friend_rewards", out var friends))
            return new(Typeset(songs), "Данные о бонусах за друзей пока недоступны.", "");
        var friendEarned = Count(friends, "earned_discount_percent");
        var friendAvailable = Count(friends, "available_discount_percent");
        var friendCarry = Count(friends, "carried_discount_percent");
        if (friendAvailable > 20 || (long)friendAvailable + friendCarry != friendEarned)
            throw new FormatException("Invalid friend bonus balance");
        var total = Count(rewards, "combined_available_discount_percent");
        if (total != available + friendAvailable || Count(rewards, "combined_monthly_cap_percent") != 40)
            throw new FormatException("Invalid combined bonus balance");
        return new(Typeset(songs), Typeset(Rows("За приглашённых друзей", friendEarned, friendAvailable, friendCarry)
                + "\nБонус за друга начисляется после его первой подтверждённой оплаты."),
            Typeset($"Всего на этот месяц: {total}% (максимум 40%)."
                + "\nЗа песни и за друзей — до 20% в месяц отдельно."
                + "\nОстаток переносится на следующие месяцы и не сгорает до использования."));
    }

    private static string Rows(string title, int earned, int available, int carry) =>
        $"{title}: {earned}%.\nНа этот месяц: {available}%.\nНа следующие месяцы: {carry}%.";

    private static int Count(JsonElement value, string key) =>
        value.ValueKind == JsonValueKind.Object && value.TryGetProperty(key, out var item) &&
        item.ValueKind == JsonValueKind.Number && item.TryGetInt32(out var number) && number >= 0
            ? number : throw new FormatException("Invalid account bonus field: " + key);

    private static string Typeset(string text) => Regex.Replace(
        Regex.Replace(text, @"(\d)\s*%", "$1\u202f%"),
        @"\b(в|к|с|у|о|и|а|во|со|об|от|до|за|на|по|из|не|ни|для|без|при) +(?=\S)",
        "$1\u00a0", RegexOptions.IgnoreCase);
}
