using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.IO;
using System.Runtime.InteropServices;

namespace JonliFonDesktop
{
    public class DesktopShortcutInfo
    {
        public string Name;
        public string FullPath;
    }

    public static class IconCustomizer
    {
        public static readonly string[] PackNames = new string[]
        {
            "Win7 Aero Shisha",
            "Qishki Muz",
            "Neon Kiber",
            "Win7 Klassik",
            "Oltin Lyuks",
            "Minimal Oq",
            "Zumrad Tabiat",
            "Retro Piksel"
        };

        public static readonly Color[] PackColors = new Color[]
        {
            Color.FromArgb(56, 189, 248),
            Color.FromArgb(224, 242, 254),
            Color.FromArgb(34, 211, 238),
            Color.FromArgb(59, 130, 246),
            Color.FromArgb(251, 191, 36),
            Color.FromArgb(241, 245, 249),
            Color.FromArgb(52, 211, 153),
            Color.FromArgb(244, 114, 182)
        };

        public static List<DesktopShortcutInfo> GetDesktopShortcuts()
        {
            List<DesktopShortcutInfo> result = new List<DesktopShortcutInfo>();
            string desktopDir = Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory);
            if (!Directory.Exists(desktopDir)) return result;

            string[] files = Directory.GetFiles(desktopDir, "*.lnk");
            for (int i = 0; i < files.Length; i++)
            {
                result.Add(new DesktopShortcutInfo
                {
                    Name = Path.GetFileNameWithoutExtension(files[i]),
                    FullPath = files[i]
                });
            }
            return result;
        }

        public static string GenerateThemeIconFile(int packIndex, int glyphIndex, bool withSnowCap)
        {
            string iconDir = Path.Combine(
                Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
                "JonliFon", "Icons");
            Directory.CreateDirectory(iconDir);

            string icoPath = Path.Combine(iconDir, string.Format("jf_icon_{0}_{1}_{2}.ico", packIndex, glyphIndex, withSnowCap ? 1 : 0));
            using (Bitmap bmp = new Bitmap(64, 64, System.Drawing.Imaging.PixelFormat.Format32bppArgb))
            {
                using (Graphics g = Graphics.FromImage(bmp))
                {
                    g.SmoothingMode = SmoothingMode.AntiAlias;
                    g.Clear(Color.Transparent);

                    Color main = PackColors[packIndex % PackColors.Length];
                    Color dark = Color.FromArgb(220, Math.Max(10, main.R / 4), Math.Max(14, main.G / 4), Math.Max(24, main.B / 3));

                    using (GraphicsPath box = CreateRoundedRect(new Rectangle(6, 10, 52, 48), 12))
                    {
                        using (LinearGradientBrush bg = new LinearGradientBrush(new Point(6, 10), new Point(58, 58), Color.FromArgb(230, main), dark))
                        {
                            g.FillPath(bg, box);
                        }
                        using (Pen border = new Pen(Color.FromArgb(220, Color.White), 2f))
                        {
                            g.DrawPath(border, box);
                        }
                    }

                    // Inner glyph shape
                    using (SolidBrush glyphBrush = new SolidBrush(packIndex == 5 ? Color.FromArgb(20, 30, 50) : Color.White))
                    {
                        int gType = glyphIndex % 4;
                        if (gType == 0)
                        {
                            g.FillEllipse(glyphBrush, 20, 22, 24, 24);
                        }
                        else if (gType == 1)
                        {
                            g.FillRectangle(glyphBrush, 19, 23, 26, 20);
                        }
                        else if (gType == 2)
                        {
                            Point[] star = new Point[] {
                                new Point(32, 19), new Point(44, 34), new Point(32, 49), new Point(20, 34)
                            };
                            g.FillPolygon(glyphBrush, star);
                        }
                        else
                        {
                            Point[] tri = new Point[] {
                                new Point(23, 21), new Point(44, 34), new Point(23, 47)
                            };
                            g.FillPolygon(glyphBrush, tri);
                        }
                    }

                    if (withSnowCap)
                    {
                        using (GraphicsPath snow = new GraphicsPath())
                        {
                            snow.AddBezier(6, 16, 18, 4, 46, 4, 58, 16);
                            snow.AddBezier(58, 16, 48, 25, 38, 18, 32, 24);
                            snow.AddBezier(32, 24, 24, 17, 14, 25, 6, 16);
                            snow.CloseFigure();
                            using (SolidBrush sb = new SolidBrush(Color.FromArgb(248, 248, 255)))
                            {
                                g.FillPath(sb, snow);
                            }
                        }
                    }
                }

                SaveBitmapAsIco(bmp, icoPath);
            }
            return icoPath;
        }

        public static bool ApplyIconToShortcut(string shortcutPath, string icoPath)
        {
            try
            {
                Type shellType = Type.GetTypeFromProgID("WScript.Shell");
                if (shellType == null) return false;
                object shell = Activator.CreateInstance(shellType);
                object shortcut = shellType.InvokeMember(
                    "CreateShortcut",
                    System.Reflection.BindingFlags.InvokeMethod,
                    null, shell, new object[] { shortcutPath });

                Type scType = shortcut.GetType();
                scType.InvokeMember("IconLocation", System.Reflection.BindingFlags.SetProperty, null, shortcut, new object[] { icoPath + ",0" });
                scType.InvokeMember("Save", System.Reflection.BindingFlags.InvokeMethod, null, shortcut, null);
                Win32Interop.SHChangeNotify(Win32Interop.SHCNE_ASSOCCHANGED, Win32Interop.SHCNF_IDLIST, IntPtr.Zero, IntPtr.Zero);
                return true;
            }
            catch
            {
                return false;
            }
        }

        private static GraphicsPath CreateRoundedRect(Rectangle r, int radius)
        {
            GraphicsPath p = new GraphicsPath();
            int d = radius * 2;
            p.AddArc(r.X, r.Y, d, d, 180, 90);
            p.AddArc(r.Right - d, r.Y, d, d, 270, 90);
            p.AddArc(r.Right - d, r.Bottom - d, d, d, 0, 90);
            p.AddArc(r.X, r.Bottom - d, d, d, 90, 90);
            p.CloseFigure();
            return p;
        }

        private static void SaveBitmapAsIco(Bitmap bmp, string outputPath)
        {
            int w = bmp.Width;
            int h = bmp.Height;
            using (FileStream fs = new FileStream(outputPath, FileMode.Create, FileAccess.Write))
            using (BinaryWriter bw = new BinaryWriter(fs))
            {
                // ICONDIR
                bw.Write((ushort)0);
                bw.Write((ushort)1);
                bw.Write((ushort)1);

                int xorSize = w * h * 4;
                int andStride = ((w + 31) / 32) * 4;
                int andSize = andStride * h;
                int imageDataSize = 40 + xorSize + andSize;

                // ICONDIRENTRY
                bw.Write((byte)(w >= 256 ? 0 : w));
                bw.Write((byte)(h >= 256 ? 0 : h));
                bw.Write((byte)0);
                bw.Write((byte)0);
                bw.Write((ushort)1);
                bw.Write((ushort)32);
                bw.Write((uint)imageDataSize);
                bw.Write((uint)22);

                // BITMAPINFOHEADER
                bw.Write((uint)40);
                bw.Write((int)w);
                bw.Write((int)(h * 2));
                bw.Write((ushort)1);
                bw.Write((ushort)32);
                bw.Write((uint)0);
                bw.Write((uint)(xorSize + andSize));
                bw.Write((int)0);
                bw.Write((int)0);
                bw.Write((uint)0);
                bw.Write((uint)0);

                // Bottom-up BGRA pixels
                for (int y = h - 1; y >= 0; y--)
                {
                    for (int x = 0; x < w; x++)
                    {
                        Color c = bmp.GetPixel(x, y);
                        bw.Write(c.B);
                        bw.Write(c.G);
                        bw.Write(c.R);
                        bw.Write(c.A);
                    }
                }

                // AND mask (all 0s, alpha channel handles transparency)
                byte[] zeros = new byte[andSize];
                bw.Write(zeros);
            }
        }
    }
}
