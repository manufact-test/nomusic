using System.Diagnostics.CodeAnalysis;
using System.Drawing;
using System.Text.RegularExpressions;
using System.Windows.Forms;

namespace Celikom.Companion;

public static class UiTypography
{
    public static string Format(string? text) => Regex.Replace(text ?? "",
        @"\b(а|и|или|что|как|в|во|к|ко|с|со|у|о|об|обо|от|до|за|из|на|по|не|ни|но|да|же|ли|бы|для|без|при|над|под)[ \u00a0]+(?=\S)",
        "$1\u00a0", RegexOptions.IgnoreCase | RegexOptions.CultureInvariant);
}

public sealed class TypographyLabel : Label
{
    public override Size GetPreferredSize(Size proposedSize)
    {
        var constrained = proposedSize.Width is > 0 and < 32767;
        var width = constrained ? proposedSize.Width : 32767;
        var border = BorderStyle == BorderStyle.None ? 0 : 2;
        var flags = TextFormatFlags.WordBreak;
        if (!UseMnemonic) flags |= TextFormatFlags.NoPrefix;
        var text = TextRenderer.MeasureText(Text, Font,
            new Size(Math.Max(1, width - Padding.Horizontal - border), 1000000), flags);
        return new Size(constrained ? width : text.Width + Padding.Horizontal + border,
            text.Height + Padding.Vertical + border);
    }

    [AllowNull]
    [System.ComponentModel.DefaultValue("")]
    public override string Text
    {
        get => base.Text;
        set => base.Text = UiTypography.Format(value);
    }
}
