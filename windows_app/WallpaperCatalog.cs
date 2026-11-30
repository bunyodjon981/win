using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Drawing2D;

namespace JonliFonDesktop
{
    public enum WallpaperCategory
    {
        Live = 0,
        Static = 1,
        Animated = 2
    }

    public enum ClickEffectType
    {
        RippleWave = 0,
        Starburst = 1,
        SnowBurst = 2,
        NeonRing = 3,
        SakuraPetals = 4,
        FireflySwarm = 5,
        CyberPulse = 6,
        CrystalShards = 7
    }

    public class WallpaperEntry
    {
        public int Id;
        public string Title;
        public string Subtitle;
        public WallpaperCategory Category;
        public int StyleIndex;
        public Color PrimaryColor;
        public Color SecondaryColor;
        public Color AccentColor;
        public bool IsSnowy;
        public float Speed;
        public int Seed;
    }

    public class SnowFlakeWin
    {
        public float X;
        public float Y;
        public float Radius;
        public float SpeedY;
        public float Phase;
        public int Alpha;
    }

    public class ClickParticleWin
    {
        public float X;
        public float Y;
        public float Vx;
        public float Vy;
        public float Size;
        public float Life;
        public float MaxLife;
        public Color Color;
    }

    public class ClickRingWin
    {
        public float X;
        public float Y;
        public float Radius;
        public float MaxRadius;
        public float Life;
        public float MaxLife;
        public Color Color;
    }

    public static class WallpaperCatalogWin
    {
        private static readonly string[] StyleNames = new string[]
        {
            "Qorli Shimoliy Yog'du", "Qishki O'rmon Qori", "Aero Kiber To'r", "Tinch Okean To'lqini",
            "Kosmik Tumanlik", "Matrix Raqamli Oqim", "Qishki Sakura", "Yaltiroq Tungi O'rmon",
            "Win7 Aero Shisha", "Suyuq Neon Plazma", "Yulduzli Parvoz", "Tog'li Quyosh Botishi",
            "Muz Kristallari", "Yomg'irli Oyna", "Quyosh Chaqnashi", "Zumrad Vodiy",
            "Qorli Tungi Shahar", "Arktika Muzligi", "Oltin Qum Barxanlari", "Prizma Nurlari"
        };

        private static readonly Color[] PrimaryPalette = new Color[]
        {
            Color.FromArgb(6, 18, 36), Color.FromArgb(10, 25, 47), Color.FromArgb(9, 8, 28), Color.FromArgb(4, 28, 50),
            Color.FromArgb(11, 6, 31), Color.FromArgb(2, 12, 6), Color.FromArgb(31, 18, 43), Color.FromArgb(5, 25, 20),
            Color.FromArgb(7, 27, 52), Color.FromArgb(23, 11, 43), Color.FromArgb(3, 7, 18), Color.FromArgb(31, 13, 30),
            Color.FromArgb(8, 47, 73), Color.FromArgb(11, 19, 32), Color.FromArgb(28, 9, 5), Color.FromArgb(4, 32, 23),
            Color.FromArgb(9, 13, 22), Color.FromArgb(7, 30, 46), Color.FromArgb(30, 20, 10), Color.FromArgb(15, 23, 42)
        };

        private static readonly Color[] SecondaryPalette = new Color[]
        {
            Color.FromArgb(14, 42, 71), Color.FromArgb(30, 58, 95), Color.FromArgb(30, 27, 75), Color.FromArgb(6, 70, 99),
            Color.FromArgb(59, 7, 100), Color.FromArgb(5, 46, 22), Color.FromArgb(76, 29, 149), Color.FromArgb(6, 78, 59),
            Color.FromArgb(2, 132, 199), Color.FromArgb(112, 26, 117), Color.FromArgb(17, 24, 39), Color.FromArgb(124, 45, 18),
            Color.FromArgb(3, 105, 161), Color.FromArgb(30, 41, 59), Color.FromArgb(127, 29, 29), Color.FromArgb(6, 95, 70),
            Color.FromArgb(30, 41, 59), Color.FromArgb(14, 116, 144), Color.FromArgb(120, 53, 15), Color.FromArgb(49, 46, 129)
        };

        private static readonly Color[] AccentPalette = new Color[]
        {
            Color.FromArgb(45, 212, 191), Color.FromArgb(224, 242, 254), Color.FromArgb(34, 211, 238), Color.FromArgb(56, 189, 248),
            Color.FromArgb(244, 114, 182), Color.FromArgb(74, 222, 128), Color.FromArgb(249, 168, 212), Color.FromArgb(253, 224, 71),
            Color.FromArgb(186, 230, 253), Color.FromArgb(56, 189, 248), Color.FromArgb(147, 197, 253), Color.FromArgb(251, 191, 36),
            Color.FromArgb(224, 242, 254), Color.FromArgb(96, 165, 250), Color.FromArgb(245, 158, 11), Color.FromArgb(52, 211, 153),
            Color.FromArgb(56, 189, 248), Color.FromArgb(240, 249, 255), Color.FromArgb(252, 211, 77), Color.FromArgb(251, 113, 133)
        };

        private static readonly bool[] SnowyStyles = new bool[]
        {
            true, true, false, false, false, false, true, false, false, false,
            false, true, true, false, false, false, true, true, false, false
        };

        private static readonly string[] Prefixes = new string[] { "Klassik", "Ultra", "Muzli", "Yorqin", "Sokin" };

        public static List<WallpaperEntry> Build300Wallpapers()
        {
            List<WallpaperEntry> list = new List<WallpaperEntry>(300);

            // 1..100: Jonli Fon
            for (int i = 0; i < 100; i++)
            {
                int sIdx = i % 20;
                int wave = i / 20;
                list.Add(new WallpaperEntry
                {
                    Id = i + 1,
                    Title = string.Format("{0} {1} #{2}", Prefixes[wave], StyleNames[sIdx], i + 1),
                    Subtitle = "Jonli Fon (Sichqoncha bilan interaktiv)",
                    Category = WallpaperCategory.Live,
                    StyleIndex = sIdx,
                    PrimaryColor = ShiftColor(PrimaryPalette[sIdx], wave * 11 + i),
                    SecondaryColor = ShiftColor(SecondaryPalette[sIdx], wave * 19 + i * 3),
                    AccentColor = ShiftAccent(AccentPalette[sIdx], wave * 17 + i * 5),
                    IsSnowy = SnowyStyles[sIdx] || (i % 4 == 0),
                    Speed = 0.85f + (i % 5) * 0.15f,
                    Seed = 1000 + i * 37
                });
            }

            // 101..200: Fon Rasm (Statik)
            for (int i = 0; i < 100; i++)
            {
                int sIdx = (i + 7) % 20;
                int wave = i / 20;
                list.Add(new WallpaperEntry
                {
                    Id = 101 + i,
                    Title = string.Format("{0} {1} HD #{2}", Prefixes[(wave + 2) % 5], StyleNames[sIdx], i + 1),
                    Subtitle = "Statik Fon Rasm (Windows 7 HD)",
                    Category = WallpaperCategory.Static,
                    StyleIndex = sIdx,
                    PrimaryColor = ShiftColor(PrimaryPalette[sIdx], wave * 13 + i * 2),
                    SecondaryColor = ShiftColor(SecondaryPalette[sIdx], wave * 23 + i * 4),
                    AccentColor = ShiftAccent(AccentPalette[sIdx], wave * 29 + i * 7),
                    IsSnowy = SnowyStyles[sIdx] || (i % 4 == 1),
                    Speed = 0f,
                    Seed = 5000 + i * 53
                });
            }

            // 201..300: Animatsiyali Fon
            for (int i = 0; i < 100; i++)
            {
                int sIdx = (i + 13) % 20;
                int wave = i / 20;
                list.Add(new WallpaperEntry
                {
                    Id = 201 + i,
                    Title = string.Format("{0} {1} Motion #{2}", Prefixes[(wave + 4) % 5], StyleNames[sIdx], i + 1),
                    Subtitle = "Animatsiyali Fon (Uzluksiz harakat)",
                    Category = WallpaperCategory.Animated,
                    StyleIndex = sIdx,
                    PrimaryColor = ShiftColor(PrimaryPalette[sIdx], wave * 17 + i * 3),
                    SecondaryColor = ShiftColor(SecondaryPalette[sIdx], wave * 31 + i * 5),
                    AccentColor = ShiftAccent(AccentPalette[sIdx], wave * 13 + i * 9),
                    IsSnowy = SnowyStyles[sIdx] || (i % 4 == 2),
                    Speed = 1.0f + (i % 6) * 0.14f,
                    Seed = 9000 + i * 71
                });
            }

            return list;
        }

        private static Color ShiftColor(Color c, int offset)
        {
            int r = Math.Max(4, Math.Min(140, c.R + (offset % 24) - 8));
            int g = Math.Max(6, Math.Min(150, c.G + ((offset * 3) % 28) - 10));
            int b = Math.Max(12, Math.Min(185, c.B + ((offset * 5) % 34) - 12));
            return Color.FromArgb(255, r, g, b);
        }

        private static Color ShiftAccent(Color c, int offset)
        {
            int r = Math.Max(60, Math.Min(255, c.R + ((offset * 7) % 40) - 20));
            int g = Math.Max(80, Math.Min(255, c.G + ((offset * 5) % 40) - 20));
            int b = Math.Max(90, Math.Min(255, c.B + ((offset * 3) % 40) - 20));
            return Color.FromArgb(255, r, g, b);
        }

        public static void RenderScene(Graphics g, int width, int height, WallpaperEntry item, float timeSec, float mouseXNorm, float mouseYNorm)
        {
            if (width <= 1 || height <= 1) return;
            g.SmoothingMode = SmoothingMode.AntiAlias;

            using (LinearGradientBrush bg = new LinearGradientBrush(
                new PointF(0, 0), new PointF(width * 0.4f, height),
                item.PrimaryColor, item.SecondaryColor))
            {
                g.FillRectangle(bg, 0, 0, width, height);
            }

            float t = timeSec * item.Speed;
            if (item.Category == WallpaperCategory.Live)
            {
                float gx = mouseXNorm * width;
                float gy = mouseYNorm * height;
                float gr = Math.Min(width, height) * 0.45f;
                using (GraphicsPath gp = new GraphicsPath())
                {
                    gp.AddEllipse(gx - gr, gy - gr, gr * 2, gr * 2);
                    using (PathGradientBrush pgb = new PathGradientBrush(gp))
                    {
                        pgb.CenterColor = Color.FromArgb(80, item.AccentColor);
                        pgb.SurroundColors = new Color[] { Color.Transparent };
                        g.FillEllipse(pgb, gx - gr, gy - gr, gr * 2, gr * 2);
                    }
                }
            }

            Random rng = new Random(item.Seed);
            for (int i = 0; i < 48; i++)
            {
                float sx = (float)(rng.NextDouble() * width);
                float sy = (float)(rng.NextDouble() * height * 0.7f);
                float r = 1f + (float)(rng.NextDouble() * 2.2f);
                int alpha = (int)(110 + 110 * Math.Sin(t * 2.0 + i));
                alpha = Math.Max(30, Math.Min(230, alpha));
                using (SolidBrush sb = new SolidBrush(Color.FromArgb(alpha, 240, 248, 255)))
                {
                    g.FillEllipse(sb, sx, sy, r * 2, r * 2);
                }
            }

            int mode = item.StyleIndex % 5;
            if (mode == 0 || mode == 1)
            {
                // Aurora / Waves
                for (int band = 0; band < 3; band++)
                {
                    List<PointF> pts = new List<PointF>();
                    float yBase = height * (0.22f + band * 0.11f);
                    pts.Add(new PointF(0, height));
                    for (int s = 0; s <= 18; s++)
                    {
                        float x = width * s / 18f;
                        float y = yBase + (float)Math.Sin(s * 0.5 + t * (0.8f + band * 0.2f) + band) * height * 0.055f;
                        pts.Add(new PointF(x, y));
                    }
                    pts.Add(new PointF(width, height));
                    using (SolidBrush wb = new SolidBrush(Color.FromArgb(55 + band * 25, item.AccentColor)))
                    {
                        g.FillPolygon(wb, pts.ToArray());
                    }
                }
            }
            else if (mode == 2)
            {
                // Cyber grid
                float horizon = height * 0.5f;
                using (Pen p = new Pen(Color.FromArgb(140, item.AccentColor), 1.6f))
                {
                    float vpX = width * (0.35f + mouseXNorm * 0.3f);
                    for (int i = -8; i <= 8; i++)
                    {
                        g.DrawLine(p, vpX, horizon, width * 0.5f + i * width * 0.15f, height);
                    }
                    float scroll = (t * 0.6f) % 1f;
                    for (int j = 0; j <= 10; j++)
                    {
                        float f = (j + scroll) / 11f;
                        float y = horizon + (height - horizon) * (f * f);
                        g.DrawLine(p, 0, y, width, y);
                    }
                }
            }
            else if (mode == 3)
            {
                // Orbs / Nebula
                for (int i = 0; i < 8; i++)
                {
                    float cx = width * (0.15f + (float)rng.NextDouble() * 0.7f) + (float)Math.Sin(t * 0.6 + i) * width * 0.04f;
                    float cy = height * (0.15f + (float)rng.NextDouble() * 0.7f) + (float)Math.Cos(t * 0.5 + i) * height * 0.04f;
                    float rad = Math.Min(width, height) * (0.07f + (float)rng.NextDouble() * 0.09f);
                    using (SolidBrush ob = new SolidBrush(Color.FromArgb(75, item.AccentColor)))
                    {
                        g.FillEllipse(ob, cx - rad, cy - rad, rad * 2, rad * 2);
                    }
                    using (Pen op = new Pen(Color.FromArgb(120, Color.White), 1.2f))
                    {
                        g.DrawEllipse(op, cx - rad, cy - rad, rad * 2, rad * 2);
                    }
                }
            }
            else
            {
                // Mountains / Glacier silhouette
                List<PointF> mPts = new List<PointF>();
                mPts.Add(new PointF(0, height));
                mPts.Add(new PointF(0, height * 0.68f));
                for (int p = 1; p <= 7; p++)
                {
                    float px = width * p / 7f;
                    float py = height * (0.68f - (p % 2 == 1 ? 0.14f : 0.05f) - (float)rng.NextDouble() * 0.06f);
                    mPts.Add(new PointF(px, py));
                }
                mPts.Add(new PointF(width, height));
                using (SolidBrush mb = new SolidBrush(Color.FromArgb(200, 8, 16, 32)))
                {
                    g.FillPolygon(mb, mPts.ToArray());
                }
                using (Pen mp = new Pen(Color.FromArgb(130, item.AccentColor), 2.0f))
                {
                    g.DrawLines(mp, mPts.ToArray());
                }
            }
        }
    }
}
