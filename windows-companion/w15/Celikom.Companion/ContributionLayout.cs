using System.Drawing;
using System.Windows.Forms;

namespace Celikom.Companion;

public static class ContributionLayout
{
    public static int ValidationHeight(Label label, string text, int width)
    {
        label.Text = text;
        return Math.Max(46, label.GetPreferredSize(new Size(Math.Max(110, width), 0)).Height + 2);
    }
}
