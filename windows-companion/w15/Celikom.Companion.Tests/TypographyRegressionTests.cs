using System.Drawing;
using System.Windows.Forms;
using Celikom.Companion;

internal static class TypographyRegressionTests
{
    public static void Run(Action<bool,string> test)
    {
        Exception? failure = null;
        var thread = new Thread(() =>
        {
            try
            {
                foreach (var fontSize in new[] { 8.5f, 12.75f, 17f })
                foreach (var width in new[] { 160, 198, 240 })
                {
                    using var label = new TypographyLabel { Font = new Font("Segoe UI", fontSize), AutoSize = false };
                    var original = "Доступна версия 0.24.99. Скачиваем в фоне…\nПовторим автоматически. Войдите в аккаунт и нажмите на кнопку.";
                    var changes = 0; label.TextChanged += (_,_) => changes++;
                    label.Text = original; label.Text = original;
                    test(changes == 1 && label.Text.Replace('\u00a0',' ') == original &&
                        label.Text.Contains("в\u00a0фоне") && label.Text.Contains("и\u00a0нажмите"),
                        "W228 all label assignments preserve wording, bind short words and do not repeatedly fire TextChanged");
                    label.Size = label.GetPreferredSize(new Size(width, 0));
                    using var image = new Bitmap(label.Width, label.Height);
                    label.DrawToBitmap(image, label.ClientRectangle);
                    test(label.Height >= TextRenderer.MeasureText(label.Text, label.Font, new Size(width, int.MaxValue),
                        TextFormatFlags.WordBreak).Height, "W228 wrapped labels fit at narrow widths and scaled fonts");
                }
                test(UiTypography.Format("Пароль: a b c\nв\nфоне") == "Пароль: a b c\nв\nфоне",
                    "W228 typography preserves Latin text and explicit line breaks");
            }
            catch (Exception e) { failure = e; }
        });
        thread.SetApartmentState(ApartmentState.STA); thread.Start(); thread.Join();
        if (failure is not null) throw new Exception("W228_TYPOGRAPHY_TEST_FAILED", failure);
    }
}
