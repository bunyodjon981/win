using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.IO;
using System.Runtime.InteropServices;
using System.Windows.Forms;
using Microsoft.Win32;

namespace JonliFonDesktop
{
    public class LiveWallpaperCanvasForm : Form
    {
        public WallpaperEntry ActiveWallpaper;
        public ClickEffectType ClickEffect = ClickEffectType.RippleWave;
        public bool SnowEnabled = true;
        public float ElapsedSeconds = 0f;
        public float MouseXNorm = 0.5f;
        public float MouseYNorm = 0.5f;

        private readonly List<ClickParticleWin> particles = new List<ClickParticleWin>();
        private readonly List<ClickRingWin> rings = new List<ClickRingWin>();
        private readonly Random rng = new Random(2026);

        public LiveWallpaperCanvasForm(WallpaperEntry initial)
        {
            ActiveWallpaper = initial;
            FormBorderStyle = FormBorderStyle.None;
            ShowInTaskbar = false;
            StartPosition = FormStartPosition.Manual;
            Bounds = Screen.PrimaryScreen.Bounds;
            DoubleBuffered = true;
            SetStyle(ControlStyles.AllPaintingInWmPaint | ControlStyles.UserPaint | ControlStyles.OptimizedDoubleBuffer, true);
        }

        public void AttachToDesktop()
        {
            IntPtr workerW = Win32Interop.GetWorkerW();
            if (workerW != IntPtr.Zero)
            {
                Win32Interop.SetParent(this.Handle, workerW);
            }
            Rectangle b = Screen.PrimaryScreen.Bounds;
            Win32Interop.SetWindowPos(this.Handle, IntPtr.Zero, 0, 0, b.Width, b.Height, 0x0040);
            Show();
        }

        public void SpawnClickBurst(int screenX, int screenY)
        {
            float x = screenX;
            float y = screenY;
            MouseXNorm = Math.Max(0f, Math.Min(1f, x / Math.Max(1, Width)));
            MouseYNorm = Math.Max(0f, Math.Min(1f, y / Math.Max(1, Height)));

            rings.Add(new ClickRingWin
            {
                X = x, Y = y, Radius = 8f, MaxRadius = 115f, Life = 0f, MaxLife = 0.7f,
                Color = ActiveWallpaper.AccentColor
            });

            int count = ClickEffect == ClickEffectType.RippleWave ? 8 : 20;
            for (int i = 0; i < count; i++)
            {
                double ang = (Math.PI * 2.0 * i / count) + (rng.NextDouble() - 0.5) * 0.4;
                double spd = 90.0 + rng.NextDouble() * 190.0;
                particles.Add(new ClickParticleWin
                {
                    X = x,
                    Y = y,
                    Vx = (float)(Math.Cos(ang) * spd),
                    Vy = (float)(Math.Sin(ang) * spd),
                    Size = 4f + (float)rng.NextDouble() * 5f,
                    Life = 0f,
                    MaxLife = 0.6f + (float)rng.NextDouble() * 0.4f,
                    Color = (i % 3 == 0) ? Color.White : ActiveWallpaper.AccentColor
                });
            }
        }

        public void Step(float dt)
        {
            if (ActiveWallpaper.Category != WallpaperCategory.Static)
            {
                ElapsedSeconds += dt;
            }
            for (int i = rings.Count - 1; i >= 0; i--)
            {
                ClickRingWin r = rings[i];
                r.Life += dt;
                if (r.Life >= r.MaxLife) { rings.RemoveAt(i); continue; }
                float p = r.Life / r.MaxLife;
                r.Radius = r.MaxRadius * (1f - (1f - p) * (1f - p));
            }
            for (int i = particles.Count - 1; i >= 0; i--)
            {
                ClickParticleWin pt = particles[i];
                pt.Life += dt;
                if (pt.Life >= pt.MaxLife) { particles.RemoveAt(i); continue; }
                pt.X += pt.Vx * dt;
                pt.Y += pt.Vy * dt;
                pt.Vx *= 0.96f;
                pt.Vy *= 0.96f;
            }
            Invalidate();
        }

        protected override void OnPaint(PaintEventArgs e)
        {
            WallpaperCatalogWin.RenderScene(e.Graphics, Width, Height, ActiveWallpaper, ElapsedSeconds, MouseXNorm, MouseYNorm);
            for (int i = 0; i < rings.Count; i++)
            {
                ClickRingWin r = rings[i];
                int alpha = Math.Max(0, Math.Min(255, (int)((1f - r.Life / r.MaxLife) * 230)));
                using (Pen p = new Pen(Color.FromArgb(alpha, r.Color), 2.5f))
                {
                    e.Graphics.DrawEllipse(p, r.X - r.Radius, r.Y - r.Radius, r.Radius * 2, r.Radius * 2);
                }
            }
            for (int i = 0; i < particles.Count; i++)
            {
                ClickParticleWin pt = particles[i];
                int alpha = Math.Max(0, Math.Min(255, (int)((1f - pt.Life / pt.MaxLife) * 255)));
                using (SolidBrush sb = new SolidBrush(Color.FromArgb(alpha, pt.Color)))
                {
                    e.Graphics.FillEllipse(sb, pt.X - pt.Size, pt.Y - pt.Size, pt.Size * 2, pt.Size * 2);
                }
            }
        }
    }

    public class SnowOverlayForm : Form
    {
        private readonly List<SnowFlakeWin> flakes = new List<SnowFlakeWin>();
        private readonly Random rng = new Random(99);
        private List<Rectangle> cachedIcons = new List<Rectangle>();
        private int iconRefreshTicks = 0;

        public bool SnowOnIconsActive = true;

        public SnowOverlayForm()
        {
            FormBorderStyle = FormBorderStyle.None;
            ShowInTaskbar = false;
            TopMost = false;
            StartPosition = FormStartPosition.Manual;
            Bounds = Screen.PrimaryScreen.Bounds;

            for (int i = 0; i < 110; i++)
            {
                flakes.Add(new SnowFlakeWin
                {
                    X = (float)(rng.NextDouble() * Bounds.Width),
                    Y = (float)(rng.NextDouble() * Bounds.Height),
                    Radius = 1.8f + (float)rng.NextDouble() * 3.5f,
                    SpeedY = 38f + (float)rng.NextDouble() * 75f,
                    Phase = (float)(rng.NextDouble() * Math.PI * 2),
                    Alpha = 145 + rng.Next(105)
                });
            }
        }

        protected override CreateParams CreateParams
        {
            get
            {
                CreateParams cp = base.CreateParams;
                cp.ExStyle |= Win32Interop.WS_EX_LAYERED | Win32Interop.WS_EX_TRANSPARENT | Win32Interop.WS_EX_TOOLWINDOW | Win32Interop.WS_EX_NOACTIVATE;
                return cp;
            }
        }

        public void StepAndRender(float dt)
        {
            if (!SnowOnIconsActive)
            {
                if (Visible) Hide();
                return;
            }
            if (!Visible) Show();

            iconRefreshTicks++;
            if (iconRefreshTicks % 30 == 1)
            {
                cachedIcons = Win32Interop.GetDesktopIconRects();
            }

            for (int i = 0; i < flakes.Count; i++)
            {
                SnowFlakeWin f = flakes[i];
                f.Y += f.SpeedY * dt;
                f.Phase += dt * 1.8f;
                f.X += (float)Math.Sin(f.Phase) * 18f * dt;
                if (f.Y > Height + 8) { f.Y = -8; f.X = (float)(rng.NextDouble() * Width); }
                if (f.X < -8) f.X = Width + 8;
                if (f.X > Width + 8) f.X = -8;
            }

            RenderLayered();
        }

        private void RenderLayered()
        {
            using (Bitmap bmp = new Bitmap(Width, Height, System.Drawing.Imaging.PixelFormat.Format32bppArgb))
            {
                using (Graphics g = Graphics.FromImage(bmp))
                {
                    g.SmoothingMode = SmoothingMode.AntiAlias;
                    g.Clear(Color.Transparent);

                    // Draw snow caps sitting right on top of Windows 7 desktop icons
                    for (int i = 0; i < cachedIcons.Count; i++)
                    {
                        Rectangle r = cachedIcons[i];
                        int capW = Math.Max(28, r.Width - 6);
                        int capX = r.Left + (r.Width - capW) / 2;
                        int capY = Math.Max(0, r.Top - 3);
                        using (GraphicsPath cap = new GraphicsPath())
                        {
                            cap.AddBezier(capX, capY + 8, capX + capW * 0.25f, capY - 4, capX + capW * 0.75f, capY - 4, capX + capW, capY + 8);
                            cap.AddBezier(capX + capW, capY + 8, capX + capW * 0.75f, capY + 14, capX + capW * 0.35f, capY + 10, capX, capY + 8);
                            cap.CloseFigure();
                            using (SolidBrush sb = new SolidBrush(Color.FromArgb(230, 244, 250, 255)))
                            {
                                g.FillPath(sb, cap);
                            }
                        }
                    }

                    // Draw falling snowflakes
                    for (int i = 0; i < flakes.Count; i++)
                    {
                        SnowFlakeWin f = flakes[i];
                        using (SolidBrush sb = new SolidBrush(Color.FromArgb(f.Alpha, 255, 255, 255)))
                        {
                            g.FillEllipse(sb, f.X - f.Radius, f.Y - f.Radius, f.Radius * 2, f.Radius * 2);
                        }
                    }
                }

                IntPtr screenDc = Win32Interop.GetDC(IntPtr.Zero);
                IntPtr memDc = Win32Interop.CreateCompatibleDC(screenDc);
                IntPtr hBitmap = IntPtr.Zero;
                IntPtr oldBitmap = IntPtr.Zero;
                try
                {
                    hBitmap = bmp.GetHbitmap(Color.FromArgb(0));
                    oldBitmap = Win32Interop.SelectObject(memDc, hBitmap);

                    Win32Interop.SIZE size;
                    size.cx = Width;
                    size.cy = Height;
                    Win32Interop.POINT topPos;
                    topPos.x = Left;
                    topPos.y = Top;
                    Win32Interop.POINT srcPos;
                    srcPos.x = 0;
                    srcPos.y = 0;
                    Win32Interop.BLENDFUNCTION blend;
                    blend.BlendOp = Win32Interop.AC_SRC_OVER;
                    blend.BlendFlags = 0;
                    blend.SourceConstantAlpha = 255;
                    blend.AlphaFormat = Win32Interop.AC_SRC_ALPHA;

                    Win32Interop.UpdateLayeredWindow(this.Handle, screenDc, ref topPos, ref size, memDc, ref srcPos, 0, ref blend, Win32Interop.ULW_ALPHA);
                }
                finally
                {
                    Win32Interop.ReleaseDC(IntPtr.Zero, screenDc);
                    if (hBitmap != IntPtr.Zero)
                    {
                        Win32Interop.SelectObject(memDc, oldBitmap);
                        Win32Interop.DeleteObject(hBitmap);
                    }
                    Win32Interop.DeleteDC(memDc);
                }
            }
        }
    }

    public class MainForm : Form
    {
        private readonly List<WallpaperEntry> allWallpapers;
        private readonly List<WallpaperEntry> filteredWallpapers = new List<WallpaperEntry>();
        private readonly LiveWallpaperCanvasForm liveForm;
        private readonly SnowOverlayForm snowOverlay;
        private readonly Timer animTimer;
        private readonly NotifyIcon trayIcon;

        private TextBox txtSearch;
        private ComboBox cmbCategory;
        private ComboBox cmbClickEffect;
        private CheckBox chkSnowOnIcons;
        private CheckBox chkStartup;
        private ListBox lstWallpapers;
        private Panel pnlPreview;
        private Label lblSelectedTitle;
        private ListBox lstShortcuts;
        private ComboBox cmbIconPack;

        private IntPtr mouseHook = IntPtr.Zero;
        private Win32Interop.LowLevelMouseProc mouseProcDelegate;
        private WallpaperEntry selectedEntry;
        private float previewTime = 0f;

        public MainForm()
        {
            allWallpapers = WallpaperCatalogWin.Build300Wallpapers();
            selectedEntry = allWallpapers[0];

            Text = "Jonli Fon Studio — Windows 7 (32-bit)";
            Size = new Size(980, 640);
            MinimumSize = new Size(840, 540);
            StartPosition = FormStartPosition.CenterScreen;
            BackColor = Color.FromArgb(10, 17, 32);
            ForeColor = Color.White;
            Font = new Font("Segoe UI", 9.5f);

            BuildUi();

            liveForm = new LiveWallpaperCanvasForm(selectedEntry);
            liveForm.AttachToDesktop();

            snowOverlay = new SnowOverlayForm();
            snowOverlay.SnowOnIconsActive = selectedEntry.IsSnowy;

            InstallMouseHook();

            animTimer = new Timer();
            animTimer.Interval = 33;
            animTimer.Tick += delegate
            {
                previewTime += 0.033f;
                liveForm.Step(0.033f);
                snowOverlay.StepAndRender(0.033f);
                pnlPreview.Invalidate();
            };
            animTimer.Start();

            trayIcon = new NotifyIcon();
            trayIcon.Text = "Jonli Fon (300 ta fon)";
            trayIcon.Icon = SystemIcons.Application;
            trayIcon.Visible = true;
            trayIcon.DoubleClick += delegate { Show(); WindowState = FormWindowState.Normal; };

            RefreshWallpaperList();
            RefreshShortcuts();
        }

        private void BuildUi()
        {
            TabControl tabs = new TabControl();
            tabs.Dock = DockStyle.Fill;

            TabPage tabGallery = new TabPage("300 ta Fonlar");
            tabGallery.BackColor = Color.FromArgb(13, 21, 38);
            tabGallery.ForeColor = Color.White;

            Panel topBar = new Panel();
            topBar.Dock = DockStyle.Top;
            topBar.Height = 52;
            topBar.Padding = new Padding(10);

            txtSearch = new TextBox();
            txtSearch.Location = new Point(12, 13);
            txtSearch.Width = 260;
            txtSearch.TextChanged += delegate { RefreshWallpaperList(); };

            cmbCategory = new ComboBox();
            cmbCategory.DropDownStyle = ComboBoxStyle.DropDownList;
            cmbCategory.Location = new Point(285, 13);
            cmbCategory.Width = 200;
            cmbCategory.Items.AddRange(new object[] {
                "Barchasi (300)", "Jonli Fon (100)", "Fon Rasm (100)", "Animatsiyali (100)", "Qorli Fonlar"
            });
            cmbCategory.SelectedIndex = 0;
            cmbCategory.SelectedIndexChanged += delegate { RefreshWallpaperList(); };

            cmbClickEffect = new ComboBox();
            cmbClickEffect.DropDownStyle = ComboBoxStyle.DropDownList;
            cmbClickEffect.Location = new Point(500, 13);
            cmbClickEffect.Width = 210;
            cmbClickEffect.Items.AddRange(new object[] {
                "To'lqin halqasi", "Yulduz chaqnashi", "Qor zarralari", "Neon doira",
                "Gul barglari", "Chiroqchalar", "Kiber impuls", "Muz qirralari"
            });
            cmbClickEffect.SelectedIndex = 0;
            cmbClickEffect.SelectedIndexChanged += delegate
            {
                liveForm.ClickEffect = (ClickEffectType)cmbClickEffect.SelectedIndex;
            };

            chkSnowOnIcons = new CheckBox();
            chkSnowOnIcons.Text = "Ikonkalar ustida qor";
            chkSnowOnIcons.AutoSize = true;
            chkSnowOnIcons.Checked = true;
            chkSnowOnIcons.Location = new Point(725, 16);
            chkSnowOnIcons.CheckedChanged += delegate
            {
                snowOverlay.SnowOnIconsActive = chkSnowOnIcons.Checked;
            };

            topBar.Controls.Add(txtSearch);
            topBar.Controls.Add(cmbCategory);
            topBar.Controls.Add(cmbClickEffect);
            topBar.Controls.Add(chkSnowOnIcons);

            lstWallpapers = new ListBox();
            lstWallpapers.Dock = DockStyle.Left;
            lstWallpapers.Width = 340;
            lstWallpapers.BackColor = Color.FromArgb(19, 30, 54);
            lstWallpapers.ForeColor = Color.White;
            lstWallpapers.BorderStyle = BorderStyle.None;
            lstWallpapers.SelectedIndexChanged += delegate
            {
                if (lstWallpapers.SelectedIndex >= 0 && lstWallpapers.SelectedIndex < filteredWallpapers.Count)
                {
                    selectedEntry = filteredWallpapers[lstWallpapers.SelectedIndex];
                    lblSelectedTitle.Text = selectedEntry.Title + " — " + selectedEntry.Subtitle;
                    liveForm.ActiveWallpaper = selectedEntry;
                    if (selectedEntry.IsSnowy) chkSnowOnIcons.Checked = true;
                    snowOverlay.SnowOnIconsActive = chkSnowOnIcons.Checked;
                }
            };

            Panel rightPanel = new Panel();
            rightPanel.Dock = DockStyle.Fill;
            rightPanel.Padding = new Padding(16);

            lblSelectedTitle = new Label();
            lblSelectedTitle.Dock = DockStyle.Top;
            lblSelectedTitle.Height = 32;
            lblSelectedTitle.Font = new Font("Segoe UI", 11f, FontStyle.Bold);
            lblSelectedTitle.Text = selectedEntry.Title;

            pnlPreview = new DoubleBufferedPanel();
            pnlPreview.Dock = DockStyle.Fill;
            pnlPreview.Paint += delegate(object s, PaintEventArgs pe)
            {
                WallpaperCatalogWin.RenderScene(pe.Graphics, pnlPreview.Width, pnlPreview.Height, selectedEntry, previewTime, 0.5f, 0.45f);
            };
            pnlPreview.MouseClick += delegate(object s, MouseEventArgs me)
            {
                liveForm.SpawnClickBurst(me.X, me.Y);
            };

            Panel btnBar = new Panel();
            btnBar.Dock = DockStyle.Bottom;
            btnBar.Height = 52;

            Button btnSetLive = new Button();
            btnSetLive.Text = "Jonli Fon Qilib Qo'yish";
            btnSetLive.BackColor = Color.FromArgb(56, 189, 248);
            btnSetLive.ForeColor = Color.Black;
            btnSetLive.FlatStyle = FlatStyle.Flat;
            btnSetLive.SetBounds(0, 8, 220, 38);
            btnSetLive.Click += delegate
            {
                liveForm.ActiveWallpaper = selectedEntry;
                liveForm.AttachToDesktop();
                snowOverlay.SnowOnIconsActive = chkSnowOnIcons.Checked || selectedEntry.IsSnowy;
            };

            Button btnSetStatic = new Button();
            btnSetStatic.Text = "Statik Fon (Win7 Desktop)";
            btnSetStatic.BackColor = Color.FromArgb(45, 212, 191);
            btnSetStatic.ForeColor = Color.Black;
            btnSetStatic.FlatStyle = FlatStyle.Flat;
            btnSetStatic.SetBounds(235, 8, 220, 38);
            btnSetStatic.Click += delegate { ApplyStaticDesktopWallpaper(selectedEntry); };

            btnBar.Controls.Add(btnSetLive);
            btnBar.Controls.Add(btnSetStatic);

            rightPanel.Controls.Add(pnlPreview);
            rightPanel.Controls.Add(lblSelectedTitle);
            rightPanel.Controls.Add(btnBar);

            tabGallery.Controls.Add(rightPanel);
            tabGallery.Controls.Add(lstWallpapers);
            tabGallery.Controls.Add(topBar);

            // Tab 2: Desktop Icon Customizer
            TabPage tabIcons = new TabPage("Ikonkalarni O'zgartirish");
            tabIcons.BackColor = Color.FromArgb(13, 21, 38);
            tabIcons.ForeColor = Color.White;
            tabIcons.Padding = new Padding(16);

            Label lblIconInfo = new Label();
            lblIconInfo.Text = "Ish stolidagi (.lnk) dastur ikonkalarini uslubini tanlab o'zgartiring:";
            lblIconInfo.Location = new Point(16, 16);
            lblIconInfo.AutoSize = true;

            cmbIconPack = new ComboBox();
            cmbIconPack.DropDownStyle = ComboBoxStyle.DropDownList;
            cmbIconPack.Location = new Point(16, 48);
            cmbIconPack.Width = 260;
            cmbIconPack.Items.AddRange(IconCustomizer.PackNames);
            cmbIconPack.SelectedIndex = 0;

            lstShortcuts = new ListBox();
            lstShortcuts.Location = new Point(16, 90);
            lstShortcuts.Size = new Size(460, 340);
            lstShortcuts.BackColor = Color.FromArgb(19, 30, 54);
            lstShortcuts.ForeColor = Color.White;

            Button btnApplyIcon = new Button();
            btnApplyIcon.Text = "Tanlangan Ikonkani O'zgartirish";
            btnApplyIcon.BackColor = Color.FromArgb(56, 189, 248);
            btnApplyIcon.ForeColor = Color.Black;
            btnApplyIcon.FlatStyle = FlatStyle.Flat;
            btnApplyIcon.SetBounds(16, 444, 240, 38);
            btnApplyIcon.Click += delegate { ApplyCustomIconToSelectedShortcut(); };

            Button btnApplyAllIcons = new Button();
            btnApplyAllIcons.Text = "Barchasini Qorli Uslubga O'tkazish";
            btnApplyAllIcons.BackColor = Color.FromArgb(45, 212, 191);
            btnApplyAllIcons.ForeColor = Color.Black;
            btnApplyAllIcons.FlatStyle = FlatStyle.Flat;
            btnApplyAllIcons.SetBounds(268, 444, 260, 38);
            btnApplyAllIcons.Click += delegate { ApplyCustomIconToAllShortcuts(); };

            chkStartup = new CheckBox();
            chkStartup.Text = "Windows 7 yoqilganda avtomatik ishga tushirish";
            chkStartup.AutoSize = true;
            chkStartup.Location = new Point(16, 496);
            chkStartup.CheckedChanged += delegate { ToggleWindowsStartup(chkStartup.Checked); };

            tabIcons.Controls.Add(lblIconInfo);
            tabIcons.Controls.Add(cmbIconPack);
            tabIcons.Controls.Add(lstShortcuts);
            tabIcons.Controls.Add(btnApplyIcon);
            tabIcons.Controls.Add(btnApplyAllIcons);
            tabIcons.Controls.Add(chkStartup);

            tabs.TabPages.Add(tabGallery);
            tabs.TabPages.Add(tabIcons);
            Controls.Add(tabs);
        }

        private void RefreshWallpaperList()
        {
            string q = txtSearch.Text.Trim().ToLowerInvariant();
            int cat = cmbCategory.SelectedIndex;
            filteredWallpapers.Clear();
            lstWallpapers.Items.Clear();

            for (int i = 0; i < allWallpapers.Count; i++)
            {
                WallpaperEntry w = allWallpapers[i];
                bool matchCat =
                    cat == 0 ||
                    (cat == 1 && w.Category == WallpaperCategory.Live) ||
                    (cat == 2 && w.Category == WallpaperCategory.Static) ||
                    (cat == 3 && w.Category == WallpaperCategory.Animated) ||
                    (cat == 4 && w.IsSnowy);
                bool matchQ = q.Length == 0 || w.Title.ToLowerInvariant().Contains(q);
                if (matchCat && matchQ)
                {
                    filteredWallpapers.Add(w);
                    lstWallpapers.Items.Add(string.Format("[#{0}] {1}", w.Id, w.Title));
                }
            }
        }

        private void RefreshShortcuts()
        {
            lstShortcuts.Items.Clear();
            List<DesktopShortcutInfo> shortcuts = IconCustomizer.GetDesktopShortcuts();
            for (int i = 0; i < shortcuts.Count; i++)
            {
                lstShortcuts.Items.Add(shortcuts[i].Name + "  (" + shortcuts[i].FullPath + ")");
            }
        }

        private void ApplyStaticDesktopWallpaper(WallpaperEntry entry)
        {
            Rectangle b = Screen.PrimaryScreen.Bounds;
            string dir = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "JonliFon");
            Directory.CreateDirectory(dir);
            string bmpPath = Path.Combine(dir, "current_win7_wallpaper.bmp");
            using (Bitmap bmp = new Bitmap(b.Width, b.Height))
            {
                using (Graphics g = Graphics.FromImage(bmp))
                {
                    WallpaperCatalogWin.RenderScene(g, b.Width, b.Height, entry, 1.5f, 0.5f, 0.5f);
                }
                bmp.Save(bmpPath, System.Drawing.Imaging.ImageFormat.Bmp);
            }
            liveForm.Hide();
            Win32Interop.SystemParametersInfo(Win32Interop.SPI_SETDESKWALLPAPER, 0, bmpPath, Win32Interop.SPIF_UPDATEINIFILE | Win32Interop.SPIF_SENDCHANGE);
            MessageBox.Show("Statik fon rasmi Windows 7 ish stoliga o'rnatildi!", "Jonli Fon", MessageBoxButtons.OK, MessageBoxIcon.Information);
        }

        private void ApplyCustomIconToSelectedShortcut()
        {
            List<DesktopShortcutInfo> shortcuts = IconCustomizer.GetDesktopShortcuts();
            int idx = lstShortcuts.SelectedIndex;
            if (idx < 0 || idx >= shortcuts.Count)
            {
                MessageBox.Show("Avval ro'yxatdan bitta dastur yorlig'ini tanlang.", "Jonli Fon");
                return;
            }
            string icoPath = IconCustomizer.GenerateThemeIconFile(cmbIconPack.SelectedIndex, idx, chkSnowOnIcons.Checked);
            if (IconCustomizer.ApplyIconToShortcut(shortcuts[idx].FullPath, icoPath))
            {
                MessageBox.Show("Ikonka muvaffaqiyatli o'zgartirildi!", "Jonli Fon");
            }
        }

        private void ApplyCustomIconToAllShortcuts()
        {
            List<DesktopShortcutInfo> shortcuts = IconCustomizer.GetDesktopShortcuts();
            int updated = 0;
            for (int i = 0; i < shortcuts.Count; i++)
            {
                string icoPath = IconCustomizer.GenerateThemeIconFile(cmbIconPack.SelectedIndex, i, chkSnowOnIcons.Checked);
                if (IconCustomizer.ApplyIconToShortcut(shortcuts[i].FullPath, icoPath)) updated++;
            }
            MessageBox.Show(string.Format("{0} ta ish stoli ikonkasi yangilandi!", updated), "Jonli Fon");
        }

        private void ToggleWindowsStartup(bool enable)
        {
            try
            {
                using (RegistryKey key = Registry.CurrentUser.OpenSubKey(@"Software\Microsoft\Windows\CurrentVersion\Run", true))
                {
                    if (key == null) return;
                    if (enable) key.SetValue("JonliFonWin7", "\"" + Application.ExecutablePath + "\"");
                    else key.DeleteValue("JonliFonWin7", false);
                }
            }
            catch { }
        }

        private void InstallMouseHook()
        {
            mouseProcDelegate = new Win32Interop.LowLevelMouseProc(MouseHookCallback);
            using (Process curProcess = Process.GetCurrentProcess())
            using (ProcessModule curModule = curProcess.MainModule)
            {
                mouseHook = Win32Interop.SetWindowsHookEx(
                    Win32Interop.WH_MOUSE_LL,
                    mouseProcDelegate,
                    Win32Interop.GetModuleHandle(curModule.ModuleName),
                    0);
            }
        }

        private IntPtr MouseHookCallback(int nCode, IntPtr wParam, IntPtr lParam)
        {
            if (nCode >= 0 && (int)wParam == Win32Interop.WM_LBUTTONDOWN)
            {
                Win32Interop.MSLLHOOKSTRUCT info = (Win32Interop.MSLLHOOKSTRUCT)Marshal.PtrToStructure(lParam, typeof(Win32Interop.MSLLHOOKSTRUCT));
                if (Win32Interop.IsPointOnDesktop(info.pt.x, info.pt.y))
                {
                    BeginInvoke((MethodInvoker)delegate
                    {
                        liveForm.SpawnClickBurst(info.pt.x, info.pt.y);
                    });
                }
            }
            return Win32Interop.CallNextHookEx(mouseHook, nCode, wParam, lParam);
        }

        protected override void OnFormClosing(FormClosingEventArgs e)
        {
            if (mouseHook != IntPtr.Zero)
            {
                Win32Interop.UnhookWindowsHookEx(mouseHook);
                mouseHook = IntPtr.Zero;
            }
            animTimer.Stop();
            snowOverlay.Close();
            liveForm.Close();
            trayIcon.Visible = false;
            base.OnFormClosing(e);
        }

        [STAThread]
        public static void Main()
        {
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);
            Application.Run(new MainForm());
        }
    }

    public class DoubleBufferedPanel : Panel
    {
        public DoubleBufferedPanel()
        {
            DoubleBuffered = true;
            SetStyle(ControlStyles.AllPaintingInWmPaint | ControlStyles.UserPaint | ControlStyles.OptimizedDoubleBuffer, true);
        }
    }
}
