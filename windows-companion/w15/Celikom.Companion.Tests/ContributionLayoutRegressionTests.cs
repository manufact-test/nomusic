using System.Drawing;
using System.Windows.Forms;
using Celikom.Companion;

internal static class ContributionLayoutRegressionTests
{
    public static void Run(Action<bool, string> test)
    {
        Exception? failure = null;
        var thread = new Thread(() =>
        {
            try
            {
                using var picker = new PopupFilePicker();
                var empty = picker.GetPreferredSize(new Size(230, 0));
                picker.SelectedFile = "Бьянка и Птаха — Дымом в облака (hitmos.fm).mp3 · 5,4 МиБ";
                var selected = picker.GetPreferredSize(new Size(230, 0));
                test(selected.Height >= empty.Height, "W226 selected filename never reduces available chooser height");
                picker.SelectedFile = string.Join(" ", Enumerable.Repeat("Длинное название песни и исполнителя", 5)) + ".mp3 · 5,4 МиБ";
                var longName = picker.GetPreferredSize(new Size(230, 0));
                var narrow = picker.GetPreferredSize(new Size(160, 0));
                test(longName.Height > selected.Height && narrow.Height > longName.Height,
                    "W226 entire long filename and size grow the chooser with wrapping at narrow widths");
                picker.Size = narrow;
                using var bitmap = new Bitmap(picker.Width, picker.Height);
                picker.DrawToBitmap(bitmap, picker.ClientRectangle);
                picker.SelectedFile = "";
                test(picker.GetPreferredSize(new Size(230, 0)) == empty, "W226 clearing selection restores normal chooser dimensions");
                using var label = new Label { Font = new Font("Segoe UI", 8.5F), Padding = new Padding(8, 5, 8, 5),
                    BorderStyle = BorderStyle.FixedSingle, TextAlign = ContentAlignment.MiddleLeft };
                const string message = "Оригинал: 3:57 · файл: 3:57.\nДлительность подходит для отправки на проверку.";
                var wide = ContributionLayout.ValidationHeight(label, message, 230);
                var tight = ContributionLayout.ValidationHeight(label, message, 140);
                test(tight > wide && tight > 56, "W226 duration panel grows past old fixed limit when its full text wraps");
                var blocked = ContributionLayout.ValidationHeight(label, string.Join(" ", Enumerable.Repeat(message, 4)), 140);
                test(blocked > tight && blocked > 108, "W226 long validation messages have no clipping height cap");
                label.Size = new Size(140, blocked);
                using var labelBitmap = new Bitmap(label.Width, label.Height);
                label.DrawToBitmap(labelBitmap, label.ClientRectangle);
            }
            catch (Exception ex) { failure = ex; }
        });
        thread.SetApartmentState(ApartmentState.STA);
        thread.Start(); thread.Join();
        if (failure is not null) throw new Exception("W226_CONTRIBUTION_LAYOUT_TEST_FAILED", failure);
    }
}
