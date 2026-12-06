package source.presentation.gui.ui;

import source.presentation.gui.asset.AssetRegistry;
import source.presentation.gui.animation.AnimationManager;
import source.presentation.gui.animation.AnimationStage;
import source.presentation.gui.animation.PulseAnimation;
import source.presentation.gui.animation.FloatingText;
import source.presentation.gui.animation.FrameAnimation;
import source.presentation.gui.animation.FlashAnimation;
import source.presentation.gui.animation.ImpactAnimation;
import source.presentation.gui.animation.LungeAnimation;
import source.presentation.gui.animation.ProjectileAnimation;
import source.presentation.gui.animation.ShakeAnimation;
import source.application.flow.MotionClassifier;
import source.application.view.AnimationEvent;
import source.application.view.CombatantView;
import source.application.view.MotionType;
import source.domain.entity.elemental.Elemental;
import source.domain.entity.skill.Skill;
import source.application.combat.TurnReport;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Khung vẽ sàn đấu pixel art 2D hiển thị anh hùng và quái vật đối đầu trên nền hầm ngục,
 * điều phối hoạt ảnh đòn đánh, đạn bay, hạt va chạm và chữ sát thương nổi mà không đọc đĩa khi vẽ.
 * Người phụ trách: Thành viên 4 (UI Pixel & Custom Components)
 */
@SuppressWarnings("this-escape")
public final class StageCanvas extends JPanel implements AnimationStage {
    private static final long serialVersionUID = 1L;

    /** Chiều cao sàn đấu mặc định (pixel). */
    private static final int DEFAULT_STAGE_HEIGHT = 180;
    /** Chiều cao sàn đấu tối thiểu (pixel). */
    private static final int MIN_STAGE_HEIGHT = 140;
    /** Kích thước chuẩn của mỗi khung sprite (pixel). */
    private static final int SPRITE_SIZE = 72;

    /** Hệ số phóng đại hiển thị của anh hùng. */
    private static final double DISPLAY_SCALE_HERO = 1.65;
    /** Hệ số phóng đại hiển thị của quái thường. */
    private static final double DISPLAY_SCALE_NORMAL = 1.65;
    /** Hệ số phóng đại hiển thị của quái trùm (Boss). */
    private static final double DISPLAY_SCALE_BOSS = 1.90;

    // =========================================================================
    // Hằng số cấu hình thời lượng hoạt ảnh chiến đấu
    // =========================================================================

    /** Thời lượng bay của đạn tầm xa (mili-giây). */
    private static final long DEFAULT_PROJECTILE_DURATION_MS = 338L;

    /** Thời lượng lao tới cận chiến (mili-giây). */
    private static final long DEFAULT_MELEE_LUNGE_DURATION_MS = 280L;

    /** Độ trễ tính tới điểm chạm đòn cận chiến ở đỉnh lao tới (mili-giây). */
    private static final long DEFAULT_MELEE_IMPACT_DELAY_MS = 140L;

    /** Thời lượng vòng xung lượng tự cường hóa / hồi máu (mili-giây). */
    private static final long DEFAULT_BUFF_PULSE_DURATION_MS = 330L;

    /** Độ trễ điểm nổ hiệu ứng tự cường hóa / hồi máu (mili-giây). */
    private static final long DEFAULT_BUFF_IMPACT_DELAY_MS = 190L;

    /** Thời lượng vòng tụ phép trước khi phóng chưởng (mili-giây). */
    private static final long DEFAULT_CASTING_PULSE_DURATION_MS = 200L;

    /** Độ trễ trước khi phóng đạn phép trong chuyển động niệm chú (mili-giây). */
    private static final long DEFAULT_CASTING_LAUNCH_DELAY_MS = 96L;

    /** Thời lượng bay của đạn phép sau khi niệm chú (mili-giây). */
    private static final long DEFAULT_CASTING_PROJECTILE_DURATION_MS = 104L;

    /** Thời lượng chớp trắng khi mục tiêu trúng đòn (mili-giây). */
    private static final long DEFAULT_HIT_FLASH_DURATION_MS = 190L;

    /** Thời lượng chớp trắng khi mục tiêu chịu sát thương theo lượt DoT (mili-giây). */
    private static final long DEFAULT_DOT_FLASH_DURATION_MS = 140L;

    /** Thời lượng rung màn hình khi nổ chí mạng hoặc đòn đánh mạnh (mili-giây). */
    private static final long DEFAULT_SCREEN_SHAKE_DURATION_MS = 260L;

    /** Thời lượng hiển thị chữ sát thương / hồi phục nổi (mili-giây). */
    private static final long DEFAULT_FLOATING_TEXT_DURATION_MS = 950L;

    /** Độ trễ chờ hoàn tất nhịp rút máu DoT đầu lượt (mili-giây). */
    private static final long DEFAULT_DOT_SETTLE_DELAY_MS = 235L;

    // =========================================================================
    // Tiện ích tính khung bao chiến binh & tọa độ đường đạn
    // =========================================================================

    /**
     * Trả về hình chữ nhật bao quanh sprite anh hùng trên sàn đấu hiện tại.
     */
    private Rectangle getHeroSpriteBounds() {
        return StageGeometry.calculateHeroSpriteBounds(getWidth(), getHeight(), heroOffsetX, SPRITE_SIZE);
    }

    /**
     * Trả về hình chữ nhật bao quanh sprite quái vật trên sàn đấu hiện tại.
     */
    private Rectangle getMonsterSpriteBounds() {
        return StageGeometry.calculateMonsterSpriteBounds(getWidth(), getHeight(), monsterOffsetX, SPRITE_SIZE);
    }

    /**
     * Tính tọa độ điểm xuất phát của đạn (x, y) dựa trên khung bao và hệ nghề của người tấn công.
     */
    private Point calculateProjectileLaunchPoint(boolean isHeroAttacker, String attackerClass) {
        return StageGeometry.calculateProjectileLaunchPoint(getHeroSpriteBounds(), getMonsterSpriteBounds(), isHeroAttacker, attackerClass);
    }

    /**
     * Tính tọa độ điểm va chạm mục tiêu (x, y) tại tâm thân của chiến binh bị tấn công.
     */
    private Point calculateProjectileTargetPoint(boolean isHeroAttacker) {
        return StageGeometry.calculateProjectileTargetPoint(getHeroSpriteBounds(), getMonsterSpriteBounds(), isHeroAttacker);
    }

    /**
     * Kiểm tra hành động phóng đạn có sử dụng kiểu mũi tên bay vòng cung ({@code ARROW}) hay không,
     * hỗ trợ truyền tên kỹ năng dự phòng.
     */
    private static boolean isArrowProjectile(String attackerClass, source.domain.entity.skill.Skill skill, String fallbackSkillName) {
        if (skill != null && skill.isMagicDamage()) {
            return false;
        }
        if (attackerClass != null) {
            String cls = attackerClass.trim().toLowerCase(java.util.Locale.ROOT);
            if (cls.equals("archer") || cls.equals("skeleton_archer")
                    || cls.equals("demon_b") || cls.equals("soldier")
                    || cls.contains("skeleton archer") || cls.contains("demon b")
                    || cls.contains("soldier") || cls.contains("bow")) {
                return true;
            }
        }
        String skillName = (skill != null && skill.getName() != null)
                ? skill.getName() : fallbackSkillName;
        if (skillName != null) {
            String lower = skillName.toLowerCase(java.util.Locale.ROOT);
            return lower.contains("arrow") || lower.contains("shot") || lower.contains("bow")
                    || lower.contains("bolt") || lower.contains("snipe") || lower.contains("volley");
        }
        return false;
    }

    /**
     * Phân giải kiểu hình ảnh đạn bay từ lớp nhân vật, kỹ năng và tên kỹ năng dự phòng.
     */
    private static ProjectileAnimation.ProjectileStyle resolveProjectileStyle(String attackerClass, source.domain.entity.skill.Skill skill, String fallbackSkillName) {
        return isArrowProjectile(attackerClass, skill, fallbackSkillName)
                ? ProjectileAnimation.ProjectileStyle.ARROW
                : ProjectileAnimation.ProjectileStyle.FIREBALL;
    }

    /** Màu đỉnh phông nền mặc định của sàn đấu. */
    private static final Color STAGE_BG_TOP = BackdropRenderer.STAGE_BG_TOP;

    /** Dữ liệu hiển thị hiện tại của anh hùng. */
    private transient CombatantView hero;
    /** Dữ liệu hiển thị hiện tại của quái vật. */
    private transient CombatantView monster;
    /** Số thứ tự tầng hầm ngục hiện tại. */
    private int floorNumber = 1;
    /** Cờ báo đang ở lượt của người chơi. */
    private boolean isPlayerTurn = true;
    /** Cờ báo trận đấu đã kết thúc. */
    private boolean isGameOver = false;
    /** Loại hầm ngục phe phái đang chọn. */
    private source.application.dungeon.FloorCatalog.DungeonType dungeonType;

    // Bộ đệm ảnh sprite giúp paintComponent không bao giờ đọc đĩa trực tiếp
    private transient BufferedImage heroSprite;
    private transient BufferedImage monsterSprite;
    private transient BufferedImage backgroundSprite;
    private transient BufferedImage heroFlashSprite;
    private transient BufferedImage monsterFlashSprite;
    private String cachedHeroKey = "";
    private String cachedMonsterKey = "";

    // Hoạt ảnh khung hình (Idle, Attack, Hurt, Death)
    private transient FrameAnimation heroIdleAnimation;
    private transient FrameAnimation monsterIdleAnimation;
    private transient FrameAnimation heroAttackAnimation;
    private transient FrameAnimation heroHurtAnimation;
    private transient FrameAnimation heroDeathAnimation;
    private transient FrameAnimation monsterAttackAnimation;
    private transient FrameAnimation monsterHurtAnimation;
    private transient FrameAnimation monsterDeathAnimation;

    // Độ lệch tọa độ động và độ mờ chớp sáng khi diễn hoạt
    private int shakeOffsetX = 0;
    private int shakeOffsetY = 0;
    private int heroOffsetX = 0;
    private int monsterOffsetX = 0;
    private float heroFlashAlpha = 0.0f;
    private float monsterFlashAlpha = 0.0f;

    /** Danh sách các chữ sát thương/hồi phục nổi đang hoạt động. */
    private final transient List<FloatingText> activeFloatingTexts = new CopyOnWriteArrayList<>();
    /** Danh sách các đường đạn đang bay. */
    private final transient List<ProjectileAnimation> activeProjectiles = new CopyOnWriteArrayList<>();
    /** Danh sách các vòng xung lượng niệm chú đang phát sáng. */
    private final transient List<PulseAnimation> activeCastingPulses = new CopyOnWriteArrayList<>();
    /** Danh sách các vụ nổ hạt va chạm đang hiển thị. */
    private final transient List<ImpactAnimation> activeImpactEffects = new CopyOnWriteArrayList<>();

    /** Bộ quản lý vòng lặp hoạt ảnh của sàn đấu. */
    private final transient AnimationManager animationManager = new AnimationManager(this);
    /** Bộ vẽ môi trường phông nền và sàn đá. */
    private final transient BackdropRenderer environmentRenderer = new BackdropRenderer();
    /** Bộ vẽ sprite chiến binh, thanh HUD mini và bảng tên. */
    private final transient CombatantRenderer combatantRenderer = new CombatantRenderer();

    /**
     * Khởi tạo khung vẽ sàn đấu với kích thước và đường viền mặc định.
     */
    public StageCanvas() {
        setPreferredSize(new Dimension(800, DEFAULT_STAGE_HEIGHT));
        setMinimumSize(new Dimension(400, MIN_STAGE_HEIGHT));
        setBackground(STAGE_BG_TOP);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_NORMAL, 1, false),
                BorderFactory.createEmptyBorder(2, 2, 2, 2)));
    }

    /**
     * Cập nhật trạng thái chiến binh và lượt đấu trên sàn, đồng bộ lại bộ đệm sprite và vẽ lại.
     */
    public void updateState(CombatantView hero, CombatantView monster, int floorNumber, boolean isPlayerTurn, boolean isGameOver) {
        this.hero = hero;
        this.monster = monster;
        this.floorNumber = Math.max(1, floorNumber);
        this.isPlayerTurn = isPlayerTurn;
        this.isGameOver = isGameOver;
        if (environmentRenderer != null && this.dungeonType == null) {
            environmentRenderer.setThemeFromMonster(monster);
        }
        syncSprites();
        repaint();
    }

    /**
     * Thiết lập loại hầm ngục phe phái để đổi chủ đề phông nền sàn đấu.
     */
    public void setDungeonType(source.application.dungeon.FloorCatalog.DungeonType dungeonType) {
        this.dungeonType = dungeonType;
        if (environmentRenderer != null) {
            environmentRenderer.setThemeFromDungeon(dungeonType);
        }
        repaint();
    }

    /** Đồng bộ ảnh tĩnh và hoạt ảnh khung hình khi chiến binh thay đổi hoặc vừa gục ngã. */
    private void syncSprites() {
        if (backgroundSprite == null) {
            backgroundSprite = AssetRegistry.getImage("assets/backgrounds/dungeon_stage.png");
        }

        // Đồng bộ Anh hùng
        String heroKey = (hero != null) ? (hero.getClassName() + ":" + hero.getName()) : "none";
        if (!heroKey.equals(cachedHeroKey) || heroSprite == null) {
            cachedHeroKey = heroKey;
            String path = SpriteResolver.resolveHeroSpritePath(hero);
            heroSprite = loadOrFallbackSprite(path, true, hero);
            heroFlashSprite = createTintedFlashImage(heroSprite);
            if (heroIdleAnimation != null) {
                animationManager.cancelAnimation(heroIdleAnimation);
                heroIdleAnimation = null;
            }
            heroDeathAnimation = null;
            List<BufferedImage> idleFrames = AssetRegistry.loadSpriteSheet(
                    SpriteResolver.resolveHeroIdleSheetPath(hero), SPRITE_SIZE, SPRITE_SIZE);
            if (!idleFrames.isEmpty()) {
                heroIdleAnimation = new FrameAnimation(idleFrames, 160L, true);
                animationManager.addAnimation(heroIdleAnimation);
            }
        }
        if (hero != null && hero.getCurrentHp() <= 0 && heroDeathAnimation == null) {
            List<BufferedImage> deathFrames = AssetRegistry.loadSpriteSheet(
                    SpriteResolver.resolveHeroDeathSheetPath(hero), SPRITE_SIZE, SPRITE_SIZE);
            if (!deathFrames.isEmpty()) {
                heroDeathAnimation = new FrameAnimation(deathFrames, 130L, false);
                animationManager.addAnimation(heroDeathAnimation);
            }
        }

        // Đồng bộ Quái vật
        String monsterKey = (monster != null)
                ? (monster.getTypeIdentifier() + ":" + monster.getName() + ":" + monster.isBoss())
                : "none";
        if (!monsterKey.equals(cachedMonsterKey) || monsterSprite == null) {
            cachedMonsterKey = monsterKey;
            String path = SpriteResolver.resolveMonsterSpritePath(monster);
            monsterSprite = loadOrFallbackSprite(path, false, monster);
            monsterFlashSprite = createTintedFlashImage(monsterSprite);
            if (monsterIdleAnimation != null) {
                animationManager.cancelAnimation(monsterIdleAnimation);
                monsterIdleAnimation = null;
            }
            monsterDeathAnimation = null;
            List<BufferedImage> idleFrames = AssetRegistry.loadSpriteSheet(
                    SpriteResolver.resolveMonsterIdleSheetPath(monster), SPRITE_SIZE, SPRITE_SIZE);
            if (!idleFrames.isEmpty()) {
                monsterIdleAnimation = new FrameAnimation(idleFrames, 170L, true);
                animationManager.addAnimation(monsterIdleAnimation);
            }
        }
        if (monster != null && monster.getCurrentHp() <= 0 && monsterDeathAnimation == null) {
            List<BufferedImage> deathFrames = AssetRegistry.loadSpriteSheet(
                    SpriteResolver.resolveMonsterDeathSheetPath(monster), SPRITE_SIZE, SPRITE_SIZE);
            if (!deathFrames.isEmpty()) {
                monsterDeathAnimation = new FrameAnimation(deathFrames, 130L, false);
                animationManager.addAnimation(monsterDeathAnimation);
            }
        }
    }

    /** Tạo ảnh bóng trắng từ sprite nguồn để làm hiệu ứng chớp sáng khi trúng đòn. */
    private static BufferedImage createTintedFlashImage(BufferedImage source) {
        return CombatantRenderer.createTintedFlashImage(source);
    }

    /** Tải ảnh sprite từ bộ đệm hoặc sinh hình đại diện theo màu chủ đề nếu thiếu tệp. */
    private BufferedImage loadOrFallbackSprite(String path, boolean isHero, CombatantView combatant) {
        BufferedImage img = AssetRegistry.getImage(path);
        if (img != null && AssetRegistry.isCached(path)) {
            return img;
        }
        Color bg = isHero ? Theme.BORDER_HERO : Theme.BORDER_MONSTER;
        String rawName = (combatant != null && combatant.getName() != null && !combatant.getName().trim().isEmpty())
                ? combatant.getName().trim()
                : (isHero ? "HER" : "MON");
        String label = rawName.substring(0, Math.min(3, rawName.length())).toUpperCase(java.util.Locale.ROOT);
        BufferedImage fallback = AssetRegistry.createFallbackPlaceholder(SPRITE_SIZE, SPRITE_SIZE, bg, label);
        return fallback != null ? fallback : img;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.setRenderingHint(
                    java.awt.RenderingHints.KEY_INTERPOLATION,
                    java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.translate(shakeOffsetX, shakeOffsetY);

            int groundY = StageGeometry.calculateGroundY(h);
            int baseDrawSize = StageGeometry.calculateDrawSpriteSize(groundY, SPRITE_SIZE);

            int heroDrawSize = (int) Math.round(baseDrawSize * DISPLAY_SCALE_HERO);
            double monsterScale = (monster != null && monster.isBoss())
                    ? DISPLAY_SCALE_BOSS : DISPLAY_SCALE_NORMAL;
            int monsterDrawSize = (int) Math.round(baseDrawSize * monsterScale);

            int heroCenterX = StageGeometry.calculateHeroCenterX(w);
            int monsterCenterX = StageGeometry.calculateMonsterCenterX(w);

            int heroX = heroCenterX - (heroDrawSize / 2) + heroOffsetX;
            int heroY = groundY - heroDrawSize;
            int monsterX = monsterCenterX - (monsterDrawSize / 2) + monsterOffsetX;
            int monsterY = groundY - monsterDrawSize;

            renderBackground(g2d, w, groundY);
            renderFloor(g2d, w, h, groundY);
            environmentRenderer.renderPedestalsAndShadows(
                    g2d,
                    heroCenterX + heroOffsetX,
                    monsterCenterX + monsterOffsetX,
                    groundY,
                    heroDrawSize,
                    monsterDrawSize,
                    isGameOver,
                    isPlayerTurn);
            renderCastingPulses(
                    g2d,
                    heroCenterX + heroOffsetX,
                    monsterCenterX + monsterOffsetX,
                    groundY - (baseDrawSize / 2));
            combatantRenderer.renderCombatants(
                    g2d,
                    hero, monster,
                    heroSprite, monsterSprite,
                    heroFlashSprite, monsterFlashSprite,
                    heroHurtAnimation, heroAttackAnimation, heroIdleAnimation, heroDeathAnimation,
                    monsterHurtAnimation, monsterAttackAnimation, monsterIdleAnimation, monsterDeathAnimation,
                    heroFlashAlpha, monsterFlashAlpha,
                    heroX, heroY, monsterX, monsterY,
                    heroDrawSize, heroDrawSize, monsterDrawSize, monsterDrawSize);
            renderTurnIndicatorsAndBadges(
                    g2d,
                    heroCenterX + heroOffsetX,
                    monsterCenterX + monsterOffsetX,
                    heroY, monsterY, groundY);
            renderProjectiles(g2d);
            renderImpactEffects(g2d);
            renderFloatingTexts(g2d);
        } finally {
            g2d.dispose();
        }
    }

    /** Vẽ phông nền sàn đấu qua {@link BackdropRenderer}. */
    private void renderBackground(Graphics2D g2d, int w, int groundY) {
        environmentRenderer.renderBackground(g2d, w, groundY, backgroundSprite);
    }

    /** Vẽ mặt sàn đá qua {@link BackdropRenderer}. */
    private void renderFloor(Graphics2D g2d, int w, int h, int groundY) {
        environmentRenderer.renderFloor(g2d, w, h, groundY);
    }

    /** Vẽ chỉ báo lượt, thanh HUD trên đầu và bảng tên qua {@link CombatantRenderer}. */
    private void renderTurnIndicatorsAndBadges(Graphics2D g2d, int heroCenterX, int monsterCenterX,
                                               int heroY, int monsterY, int groundY) {
        combatantRenderer.renderTurnIndicatorsAndBadges(g2d, hero, monster, isGameOver, isPlayerTurn, heroCenterX, monsterCenterX, heroY, monsterY, groundY);
    }

    /** Vẽ và dọn dẹp các vòng xung lượng niệm chú đã kết thúc. */
    private void renderCastingPulses(Graphics2D g2d, int heroCx, int monsterCx, int cy) {
        for (PulseAnimation pulse : activeCastingPulses) {
            if (!pulse.isFinished()) {
                int cx = pulse.isAttackerHero() ? heroCx : monsterCx;
                pulse.render(g2d, cx, cy);
            }
        }
        activeCastingPulses.removeIf(PulseAnimation::isFinished);
    }

    /** Vẽ và dọn dẹp các đường đạn đã bay tới đích. */
    private void renderProjectiles(Graphics2D g2d) {
        for (ProjectileAnimation proj : activeProjectiles) {
            if (!proj.isFinished()) {
                proj.render(g2d);
            }
        }
        activeProjectiles.removeIf(ProjectileAnimation::isFinished);
    }

    /** Vẽ và dọn dẹp các hiệu ứng nổ va chạm đã kết thúc. */
    private void renderImpactEffects(Graphics2D g2d) {
        for (ImpactAnimation effect : activeImpactEffects) {
            if (!effect.isFinished()) {
                effect.render(g2d);
            }
        }
        activeImpactEffects.removeIf(ImpactAnimation::isFinished);
    }

    /** Vẽ và dọn dẹp các chữ nổi đã hết thời gian hiển thị. */
    private void renderFloatingTexts(Graphics2D g2d) {
        for (FloatingText ft : activeFloatingTexts) {
            if (!ft.isFinished()) {
                ft.render(g2d);
            }
        }
        activeFloatingTexts.removeIf(FloatingText::isFinished);
    }

    /** Sinh hiệu ứng nổ va chạm tại tọa độ cho trước với màu mặc định của loại va chạm. */
    private void spawnImpactEffect(int x, int y, ImpactAnimation.ImpactType type) {
        spawnImpactEffect(x, y, type, null);
    }

    /** Sinh hiệu ứng nổ va chạm tại tọa độ cho trước với màu tùy chỉnh. */
    private void spawnImpactEffect(int x, int y, ImpactAnimation.ImpactType type, Color customColor) {
        ImpactAnimation effect = new ImpactAnimation(x, y, type, customColor);
        activeImpactEffects.add(effect);
        animationManager.addAnimation(effect);
    }

    /** Sinh hiệu ứng nổ va chạm theo nguyên tố kỹ năng và trạng thái chí mạng. */
    private void spawnImpactEffect(int x, int y, Elemental element, boolean isCrit) {
        ImpactAnimation.ImpactType type = isCrit
                ? ImpactAnimation.ImpactType.CRITICAL
                : (element != null && element != Elemental.NORMAL
                        ? ImpactAnimation.ImpactType.MAGIC_BURST
                        : ImpactAnimation.ImpactType.NORMAL);
        Color color = ImpactAnimation.resolveElementColor(element);
        spawnImpactEffect(x, y, type, color);
    }

    /**
     * Thực thi chuyển động ra đòn dựa trên sự kiện hành động và báo cáo lượt.
     */
    @Override
    public void playActionMotion(
            AnimationEvent actionEvent,
            TurnReport report,
            Runnable onImpact,
            Runnable onComplete) {
        if (actionEvent == null) {
            if (onImpact != null) {
                onImpact.run();
            }
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }

        String heroName = hero != null ? hero.getName() : "";
        boolean isHeroAttacker = !heroName.isEmpty() && heroName.equalsIgnoreCase(actionEvent.getSourceName());
        String attackerClass = isHeroAttacker
                ? (hero != null ? hero.getClassName() : "Hero")
                : (monster != null ? monster.getTypeIdentifier() : "Monster");
        Skill skill = findSkillForAction(report, actionEvent.getSourceName());
        Elemental elem = resolveEventElement(actionEvent, report);
        MotionType motion = actionEvent.getMotionType();
        if (motion == null) {
            motion = MotionClassifier.classify(skill, attackerClass);
        }
        if (motion == null) {
            motion = MotionType.MELEE;
        }

        if (isHeroAttacker) {
            triggerHeroAttack();
        } else {
            triggerMonsterAttack();
        }

        switch (motion) {
            case PROJECTILE -> {
                Point launch = calculateProjectileLaunchPoint(isHeroAttacker, attackerClass);
                Point target = calculateProjectileTargetPoint(isHeroAttacker);
                ProjectileAnimation.ProjectileStyle style = resolveProjectileStyle(
                        attackerClass, skill, actionEvent.getDescription());
                ProjectileAnimation.TrajectoryMode mode = (style == ProjectileAnimation.ProjectileStyle.ARROW)
                        ? ProjectileAnimation.TrajectoryMode.PARABOLIC
                        : ProjectileAnimation.TrajectoryMode.LINEAR;
                float arc = (style == ProjectileAnimation.ProjectileStyle.ARROW) ? 28.0f : 0.0f;
                ProjectileAnimation proj = new ProjectileAnimation(
                        DEFAULT_PROJECTILE_DURATION_MS,
                        launch.x, launch.y, target.x, target.y,
                        style, mode, arc, resolvePulseColor(elem));
                if (onImpact != null) {
                    proj.onImpact(onImpact);
                }
                if (onComplete != null) {
                    proj.onComplete(onComplete);
                }
                activeProjectiles.add(proj);
                animationManager.addAnimation(proj);
            }
            case CASTING -> {
                Color pulseColor = resolvePulseColor(elem);
                PulseAnimation pulse = new PulseAnimation(DEFAULT_CASTING_PULSE_DURATION_MS, isHeroAttacker, pulseColor);
                activeCastingPulses.add(pulse);
                animationManager.addAnimation(pulse);

                Point launch = calculateProjectileLaunchPoint(isHeroAttacker, attackerClass);
                Point target = calculateProjectileTargetPoint(isHeroAttacker);
                animationManager.startAnimation(DEFAULT_CASTING_LAUNCH_DELAY_MS, p -> {}, () -> {
                    ProjectileAnimation orb = new ProjectileAnimation(
                            DEFAULT_CASTING_PROJECTILE_DURATION_MS,
                            launch.x, launch.y, target.x, target.y,
                            ProjectileAnimation.ProjectileStyle.ARCANE_ORB,
                            ProjectileAnimation.TrajectoryMode.LINEAR,
                            0.0f, pulseColor);
                    if (onImpact != null) {
                        orb.onImpact(onImpact);
                    }
                    if (onComplete != null) {
                        orb.onComplete(onComplete);
                    }
                    activeProjectiles.add(orb);
                    animationManager.addAnimation(orb);
                });
            }
            case BUFF -> {
                PulseAnimation pulse = new PulseAnimation(
                        DEFAULT_BUFF_PULSE_DURATION_MS, isHeroAttacker, Theme.EMERALD_BRIGHT);
                if (onComplete != null) {
                    pulse.onComplete(onComplete);
                }
                activeCastingPulses.add(pulse);
                animationManager.addAnimation(pulse);
                if (onImpact != null) {
                    animationManager.startAnimation(DEFAULT_BUFF_IMPACT_DELAY_MS, p -> {}, onImpact);
                }
            }
            case MELEE -> {
                int w = getWidth() > 0 ? getWidth() : 800;
                int maxDist = Math.max(40, w / 5);
                LungeAnimation lunge = new LungeAnimation(
                        DEFAULT_MELEE_LUNGE_DURATION_MS,
                        isHeroAttacker,
                        maxDist,
                        offset -> {
                            if (isHeroAttacker) {
                                heroOffsetX = offset;
                            } else {
                                monsterOffsetX = offset;
                            }
                        });
                if (onComplete != null) {
                    lunge.onComplete(onComplete);
                }
                animationManager.addAnimation(lunge);
                if (onImpact != null) {
                    animationManager.startAnimation(DEFAULT_MELEE_IMPACT_DELAY_MS, p -> {}, onImpact);
                }
            }
        }
    }

    /**
     * Thực thi phản ứng trúng đòn cho danh sách sự kiện va chạm kèm thông tin báo cáo lượt.
     */
    @Override
    public void playImpactEvents(List<AnimationEvent> impactEvents, TurnReport report) {
        if (impactEvents == null || impactEvents.isEmpty()) {
            return;
        }
        int w = getWidth() > 0 ? getWidth() : 800;
        int h = getHeight() > 0 ? getHeight() : DEFAULT_STAGE_HEIGHT;
        int groundY = StageGeometry.calculateGroundY(h);
        int baseDrawSize = StageGeometry.calculateDrawSpriteSize(groundY, SPRITE_SIZE);
        int heroCenterX = StageGeometry.calculateHeroCenterX(w);
        int monsterCenterX = StageGeometry.calculateMonsterCenterX(w);
        int baseTextY = Math.max(36, groundY - baseDrawSize - 10);
        int impactY = groundY - (baseDrawSize / 2);
        String heroName = hero != null ? hero.getName() : "";

        int stackIndex = 0;
        for (AnimationEvent ev : impactEvents) {
            if (ev == null || ev.getType() == null) {
                continue;
            }
            boolean isTargetHero = !heroName.isEmpty() && heroName.equalsIgnoreCase(ev.getTargetName());
            int cx = isTargetHero ? heroCenterX : monsterCenterX;
            int textY = baseTextY - (stackIndex * 14);
            Elemental elem = resolveEventElement(ev, report);

            switch (ev.getType()) {
                case DAMAGE_HP, CRITICAL_HIT -> {
                    if (isTargetHero) {
                        triggerHeroHurt();
                        animationManager.addAnimation(
                                new FlashAnimation(DEFAULT_HIT_FLASH_DURATION_MS, a -> heroFlashAlpha = a));
                    } else {
                        triggerMonsterHurt();
                        animationManager.addAnimation(
                                new FlashAnimation(DEFAULT_HIT_FLASH_DURATION_MS, a -> monsterFlashAlpha = a));
                    }
                    boolean crit = ev.isCrit() || ev.getType() == AnimationEvent.EventType.CRITICAL_HIT;
                    spawnImpactEffect(cx, impactY, elem, crit);
                    String txt = crit ? ("CRIT! -" + ev.getValue()) : ("-" + ev.getValue());
                    Color col = crit ? Theme.GOLD_BRIGHT : Theme.RUBY_BRIGHT;
                    FloatingText ft = new FloatingText(
                            txt, cx, textY, DEFAULT_FLOATING_TEXT_DURATION_MS,
                            col, crit ? Theme.FONT_HEADER : Theme.FONT_BODY_BOLD);
                    activeFloatingTexts.add(ft);
                    animationManager.addAnimation(ft);

                    if (crit) {
                        animationManager.addAnimation(new ShakeAnimation(
                                DEFAULT_SCREEN_SHAKE_DURATION_MS, 6.0f, (ox, oy) -> {
                                    shakeOffsetX = ox;
                                    shakeOffsetY = oy;
                                }));
                    }
                    stackIndex++;
                }
                case DAMAGE_SHIELD -> {
                    spawnImpactEffect(cx, impactY, ImpactAnimation.ImpactType.BLUNT, Theme.SHIELD_BAR);
                    FloatingText ft = new FloatingText(
                            "-" + ev.getValue() + " SHIELD", cx, textY,
                            DEFAULT_FLOATING_TEXT_DURATION_MS, Theme.SHIELD_BAR, Theme.FONT_BODY_BOLD);
                    activeFloatingTexts.add(ft);
                    animationManager.addAnimation(ft);
                    stackIndex++;
                }
                case HEAL_HP -> {
                    FloatingText ft = new FloatingText(
                            "+" + ev.getValue() + " HP", cx, textY,
                            DEFAULT_FLOATING_TEXT_DURATION_MS, Theme.EMERALD_BRIGHT, Theme.FONT_BODY_BOLD);
                    activeFloatingTexts.add(ft);
                    animationManager.addAnimation(ft);
                    stackIndex++;
                }
                case RESTORE_STA -> {
                    FloatingText ft = new FloatingText(
                            "+" + ev.getValue() + " STA", cx, textY,
                            DEFAULT_FLOATING_TEXT_DURATION_MS, Theme.SAPPHIRE, Theme.FONT_BODY_BOLD);
                    activeFloatingTexts.add(ft);
                    animationManager.addAnimation(ft);
                    stackIndex++;
                }
                case MISS -> {
                    FloatingText ft = new FloatingText(
                            "MISS!", cx, textY,
                            DEFAULT_FLOATING_TEXT_DURATION_MS, Theme.TEXT_SECONDARY, Theme.FONT_BODY_BOLD);
                    activeFloatingTexts.add(ft);
                    animationManager.addAnimation(ft);
                    stackIndex++;
                }
                case EFFECT_APPLIED, EFFECT_RESISTED, EFFECT_EXPIRED -> {
                    String desc = (ev.getDescription() != null && !ev.getDescription().isEmpty())
                            ? ev.getDescription() : ev.getType().name();
                    Color col = ev.getType() == AnimationEvent.EventType.EFFECT_APPLIED
                            ? Theme.PURPLE : Theme.TEXT_MUTED;
                    FloatingText ft = new FloatingText(
                            desc, cx, textY,
                            DEFAULT_FLOATING_TEXT_DURATION_MS, col, Theme.FONT_CAPTION_BOLD);
                    activeFloatingTexts.add(ft);
                    animationManager.addAnimation(ft);
                    stackIndex++;
                }
                case DEFEAT -> syncSprites();
                default -> { /* ACTION_NAME / EFFECT_TICK xử lý ở giai đoạn riêng */ }
            }
        }
    }

    /**
     * Thực thi phản ứng rút máu theo lượt (DoT) đầu lượt trên mục tiêu.
     */
    @Override
    public void playDotTick(AnimationEvent dotEvent, Runnable onComplete) {
        if (dotEvent == null) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }
        int w = getWidth() > 0 ? getWidth() : 800;
        int h = getHeight() > 0 ? getHeight() : DEFAULT_STAGE_HEIGHT;
        int groundY = StageGeometry.calculateGroundY(h);
        int baseDrawSize = StageGeometry.calculateDrawSpriteSize(groundY, SPRITE_SIZE);
        String heroName = hero != null ? hero.getName() : "";
        boolean isTargetHero = !heroName.isEmpty() && heroName.equalsIgnoreCase(dotEvent.getTargetName());
        int cx = isTargetHero ? StageGeometry.calculateHeroCenterX(w) : StageGeometry.calculateMonsterCenterX(w);
        int textY = Math.max(36, groundY - baseDrawSize - 10);

        boolean isHealTick = dotEvent.getDescription() != null
                && dotEvent.getDescription().toLowerCase(java.util.Locale.ROOT).contains("regen");
        if (!isHealTick) {
            if (isTargetHero) {
                animationManager.addAnimation(
                        new FlashAnimation(DEFAULT_DOT_FLASH_DURATION_MS, a -> heroFlashAlpha = a));
            } else {
                animationManager.addAnimation(
                        new FlashAnimation(DEFAULT_DOT_FLASH_DURATION_MS, a -> monsterFlashAlpha = a));
            }
        }

        String label = isHealTick ? ("+" + dotEvent.getValue() + " HP") : ("-" + dotEvent.getValue());
        Color color = isHealTick ? Theme.EMERALD_BRIGHT : Theme.PURPLE;
        FloatingText ft = new FloatingText(
                label, cx, textY, DEFAULT_FLOATING_TEXT_DURATION_MS, color, Theme.FONT_BODY_BOLD);
        activeFloatingTexts.add(ft);
        animationManager.addAnimation(ft);

        if (onComplete != null) {
            animationManager.startAnimation(DEFAULT_DOT_SETTLE_DELAY_MS, p -> {}, onComplete);
        }
    }

    /** Tìm kỹ năng tương ứng với tên người hành động trong báo cáo lượt. */
    private Skill findSkillForAction(TurnReport report, String attackerName) {
        if (report != null && report.getActionRecords() != null) {
            for (TurnReport.ActionRecord r : report.getActionRecords()) {
                if (r.getAttackerName() != null && r.getAttackerName().equalsIgnoreCase(attackerName)) {
                    return r.getSkill();
                }
            }
            if (!report.getActionRecords().isEmpty()) {
                return report.getActionRecords().get(0).getSkill();
            }
        }
        return null;
    }

    /** Tra cứu nguyên tố của kỹ năng gây ra sự kiện hoạt ảnh. */
    private Elemental resolveEventElement(AnimationEvent event, TurnReport report) {
        if (event != null && report != null) {
            Skill skill = findSkillForAction(report, event.getSourceName());
            if (skill != null) {
                return skill.getElemental();
            }
        }
        return null;
    }

    /** Phân giải màu vòng xung lượng niệm chú theo nguyên tố kỹ năng. */
    private Color resolvePulseColor(Elemental element) {
        if (element == null) {
            return Theme.SAPPHIRE;
        }
        return switch (element) {
            case FIRE -> Theme.RUBY;
            case WATER -> Theme.SAPPHIRE;
            case WIND -> Theme.EMERALD;
            case GROUND -> Theme.AMBER;
            case LIGHTNING -> new Color(255, 240, 60);
            case HOLY -> Theme.GOLD_BRIGHT;
            case DARK -> Theme.PURPLE;
            case NORMAL -> Theme.ELEM_NORMAL;
        };
    }

    /**
     * Trả về bộ quản lý hoạt ảnh đang điều phối khung vẽ này.
     */
    public AnimationManager getAnimationManager() {
        return animationManager;
    }

    /** Kích hoạt hoạt ảnh khung hình tấn công của anh hùng. */
    private void triggerHeroAttack() {
        if (hero == null) {
            return;
        }
        String path = SpriteResolver.resolveHeroAttackSheetPath(hero);
        List<BufferedImage> frames = AssetRegistry.loadSpriteSheet(path, SPRITE_SIZE, SPRITE_SIZE);
        if (!frames.isEmpty()) {
            if (heroAttackAnimation != null) {
                animationManager.cancelAnimation(heroAttackAnimation);
            }
            heroAttackAnimation = new FrameAnimation(frames, 85L, false);
            animationManager.addAnimation(heroAttackAnimation);
        }
    }

    /** Kích hoạt hoạt ảnh khung hình trúng đòn của anh hùng. */
    private void triggerHeroHurt() {
        if (hero == null) {
            return;
        }
        String path = SpriteResolver.resolveHeroHurtSheetPath(hero);
        List<BufferedImage> frames = AssetRegistry.loadSpriteSheet(path, SPRITE_SIZE, SPRITE_SIZE);
        if (!frames.isEmpty()) {
            if (heroHurtAnimation != null) {
                animationManager.cancelAnimation(heroHurtAnimation);
            }
            heroHurtAnimation = new FrameAnimation(frames, 95L, false);
            animationManager.addAnimation(heroHurtAnimation);
        }
    }

    /** Kích hoạt hoạt ảnh khung hình tấn công của quái vật. */
    private void triggerMonsterAttack() {
        if (monster == null) {
            return;
        }
        String path = SpriteResolver.resolveMonsterAttackSheetPath(monster);
        List<BufferedImage> frames = AssetRegistry.loadSpriteSheet(path, SPRITE_SIZE, SPRITE_SIZE);
        if (!frames.isEmpty()) {
            if (monsterAttackAnimation != null) {
                animationManager.cancelAnimation(monsterAttackAnimation);
            }
            monsterAttackAnimation = new FrameAnimation(frames, 85L, false);
            animationManager.addAnimation(monsterAttackAnimation);
        }
    }

    /** Kích hoạt hoạt ảnh khung hình trúng đòn của quái vật. */
    private void triggerMonsterHurt() {
        if (monster == null) {
            return;
        }
        String path = SpriteResolver.resolveMonsterHurtSheetPath(monster);
        List<BufferedImage> frames = AssetRegistry.loadSpriteSheet(path, SPRITE_SIZE, SPRITE_SIZE);
        if (!frames.isEmpty()) {
            if (monsterHurtAnimation != null) {
                animationManager.cancelAnimation(monsterHurtAnimation);
            }
            monsterHurtAnimation = new FrameAnimation(frames, 95L, false);
            animationManager.addAnimation(monsterHurtAnimation);
        }
    }

    /**
     * Hủy toàn bộ hoạt ảnh đang chạy và đặt lại trạng thái dịch chuyển của sàn đấu.
     */
    public void clearAnimations() {
        animationManager.cancelAll();
        heroIdleAnimation = null;
        monsterIdleAnimation = null;
        heroAttackAnimation = null;
        heroHurtAnimation = null;
        heroDeathAnimation = null;
        monsterAttackAnimation = null;
        monsterHurtAnimation = null;
        monsterDeathAnimation = null;
        activeFloatingTexts.clear();
        activeProjectiles.clear();
        activeCastingPulses.clear();
        activeImpactEffects.clear();
        shakeOffsetX = 0;
        shakeOffsetY = 0;
        heroOffsetX = 0;
        monsterOffsetX = 0;
        heroFlashAlpha = 0.0f;
        monsterFlashAlpha = 0.0f;
        cachedHeroKey = "";
        cachedMonsterKey = "";
        repaint();
    }
}
