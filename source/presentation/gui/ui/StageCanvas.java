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

@SuppressWarnings("this-escape")
public final class StageCanvas extends JPanel implements AnimationStage {
    private static final long serialVersionUID = 1L;

    private static final int DEFAULT_STAGE_HEIGHT = 180;

    private static final int MIN_STAGE_HEIGHT = 140;

    private static final int SPRITE_SIZE = 72;

    private static final double DISPLAY_SCALE_HERO = 1.65;

    private static final double DISPLAY_SCALE_NORMAL = 1.65;

    private static final double DISPLAY_SCALE_BOSS = 1.90;

    private static final long DEFAULT_PROJECTILE_DURATION_MS = 338L;

    private static final long DEFAULT_MELEE_LUNGE_DURATION_MS = 280L;

    private static final long DEFAULT_MELEE_IMPACT_DELAY_MS = 140L;

    private static final long DEFAULT_BUFF_PULSE_DURATION_MS = 330L;

    private static final long DEFAULT_BUFF_IMPACT_DELAY_MS = 190L;

    private static final long DEFAULT_CASTING_PULSE_DURATION_MS = 200L;

    private static final long DEFAULT_CASTING_LAUNCH_DELAY_MS = 96L;

    private static final long DEFAULT_CASTING_PROJECTILE_DURATION_MS = 104L;

    private static final long DEFAULT_HIT_FLASH_DURATION_MS = 190L;

    private static final long DEFAULT_DOT_FLASH_DURATION_MS = 140L;

    private static final long DEFAULT_SCREEN_SHAKE_DURATION_MS = 260L;

    private static final long DEFAULT_FLOATING_TEXT_DURATION_MS = 950L;

    private static final long DEFAULT_DOT_SETTLE_DELAY_MS = 235L;

    private Rectangle getHeroSpriteBounds() {
        return StageGeometry.calculateHeroSpriteBounds(getWidth(), getHeight(), heroOffsetX, SPRITE_SIZE);
    }

    private Rectangle getMonsterSpriteBounds() {
        return StageGeometry.calculateMonsterSpriteBounds(getWidth(), getHeight(), monsterOffsetX, SPRITE_SIZE);
    }

    private Point calculateProjectileLaunchPoint(boolean isHeroAttacker, String attackerClass) {
        return StageGeometry.calculateProjectileLaunchPoint(getHeroSpriteBounds(), getMonsterSpriteBounds(), isHeroAttacker, attackerClass);
    }

    private Point calculateProjectileTargetPoint(boolean isHeroAttacker) {
        return StageGeometry.calculateProjectileTargetPoint(getHeroSpriteBounds(), getMonsterSpriteBounds(), isHeroAttacker);
    }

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

    private static ProjectileAnimation.ProjectileStyle resolveProjectileStyle(String attackerClass, source.domain.entity.skill.Skill skill, String fallbackSkillName) {
        return isArrowProjectile(attackerClass, skill, fallbackSkillName)
                ? ProjectileAnimation.ProjectileStyle.ARROW
                : ProjectileAnimation.ProjectileStyle.FIREBALL;
    }

    private static final Color STAGE_BG_TOP = BackdropRenderer.STAGE_BG_TOP;

    private transient CombatantView hero;

    private transient CombatantView monster;

    private int floorNumber = 1;

    private boolean isPlayerTurn = true;

    private boolean isGameOver = false;

    private source.application.dungeon.FloorCatalog.DungeonType dungeonType;

    private transient BufferedImage heroSprite;
    private transient BufferedImage monsterSprite;
    private transient BufferedImage backgroundSprite;
    private transient BufferedImage heroFlashSprite;
    private transient BufferedImage monsterFlashSprite;
    private String cachedHeroKey = "";
    private String cachedMonsterKey = "";

    private transient FrameAnimation heroIdleAnimation;
    private transient FrameAnimation monsterIdleAnimation;
    private transient FrameAnimation heroAttackAnimation;
    private transient FrameAnimation heroHurtAnimation;
    private transient FrameAnimation heroDeathAnimation;
    private transient FrameAnimation monsterAttackAnimation;
    private transient FrameAnimation monsterHurtAnimation;
    private transient FrameAnimation monsterDeathAnimation;

    private int shakeOffsetX = 0;
    private int shakeOffsetY = 0;
    private int heroOffsetX = 0;
    private int monsterOffsetX = 0;
    private float heroFlashAlpha = 0.0f;
    private float monsterFlashAlpha = 0.0f;

    private final transient List<FloatingText> activeFloatingTexts = new CopyOnWriteArrayList<>();

    private final transient List<ProjectileAnimation> activeProjectiles = new CopyOnWriteArrayList<>();

    private final transient List<PulseAnimation> activeCastingPulses = new CopyOnWriteArrayList<>();

    private final transient List<ImpactAnimation> activeImpactEffects = new CopyOnWriteArrayList<>();

    private final transient AnimationManager animationManager = new AnimationManager(this);

    private final transient BackdropRenderer environmentRenderer = new BackdropRenderer();

    private final transient CombatantRenderer combatantRenderer = new CombatantRenderer();

    public StageCanvas() {
        setPreferredSize(new Dimension(800, DEFAULT_STAGE_HEIGHT));
        setMinimumSize(new Dimension(400, MIN_STAGE_HEIGHT));
        setBackground(STAGE_BG_TOP);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_NORMAL, 1, false),
                BorderFactory.createEmptyBorder(2, 2, 2, 2)));
    }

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

    public void setDungeonType(source.application.dungeon.FloorCatalog.DungeonType dungeonType) {
        this.dungeonType = dungeonType;
        if (environmentRenderer != null) {
            environmentRenderer.setThemeFromDungeon(dungeonType);
        }
        repaint();
    }

    private void syncSprites() {
        if (backgroundSprite == null) {
            backgroundSprite = AssetRegistry.getImage("assets/backgrounds/dungeon_stage.png");
        }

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

    private static BufferedImage createTintedFlashImage(BufferedImage source) {
        return CombatantRenderer.createTintedFlashImage(source);
    }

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

    private void renderBackground(Graphics2D g2d, int w, int groundY) {
        environmentRenderer.renderBackground(g2d, w, groundY, backgroundSprite);
    }

    private void renderFloor(Graphics2D g2d, int w, int h, int groundY) {
        environmentRenderer.renderFloor(g2d, w, h, groundY);
    }

    private void renderTurnIndicatorsAndBadges(Graphics2D g2d, int heroCenterX, int monsterCenterX,
                                               int heroY, int monsterY, int groundY) {
        combatantRenderer.renderTurnIndicatorsAndBadges(g2d, hero, monster, isGameOver, isPlayerTurn, heroCenterX, monsterCenterX, heroY, monsterY, groundY);
    }

    private void renderCastingPulses(Graphics2D g2d, int heroCx, int monsterCx, int cy) {
        for (PulseAnimation pulse : activeCastingPulses) {
            if (!pulse.isFinished()) {
                int cx = pulse.isAttackerHero() ? heroCx : monsterCx;
                pulse.render(g2d, cx, cy);
            }
        }
        activeCastingPulses.removeIf(PulseAnimation::isFinished);
    }

    private void renderProjectiles(Graphics2D g2d) {
        for (ProjectileAnimation proj : activeProjectiles) {
            if (!proj.isFinished()) {
                proj.render(g2d);
            }
        }
        activeProjectiles.removeIf(ProjectileAnimation::isFinished);
    }

    private void renderImpactEffects(Graphics2D g2d) {
        for (ImpactAnimation effect : activeImpactEffects) {
            if (!effect.isFinished()) {
                effect.render(g2d);
            }
        }
        activeImpactEffects.removeIf(ImpactAnimation::isFinished);
    }

    private void renderFloatingTexts(Graphics2D g2d) {
        for (FloatingText ft : activeFloatingTexts) {
            if (!ft.isFinished()) {
                ft.render(g2d);
            }
        }
        activeFloatingTexts.removeIf(FloatingText::isFinished);
    }

    private void spawnImpactEffect(int x, int y, ImpactAnimation.ImpactType type) {
        spawnImpactEffect(x, y, type, null);
    }

    private void spawnImpactEffect(int x, int y, ImpactAnimation.ImpactType type, Color customColor) {
        ImpactAnimation effect = new ImpactAnimation(x, y, type, customColor);
        activeImpactEffects.add(effect);
        animationManager.addAnimation(effect);
    }

    private void spawnImpactEffect(int x, int y, Elemental element, boolean isCrit) {
        ImpactAnimation.ImpactType type = isCrit
                ? ImpactAnimation.ImpactType.CRITICAL
                : (element != null && element != Elemental.NORMAL
                        ? ImpactAnimation.ImpactType.MAGIC_BURST
                        : ImpactAnimation.ImpactType.NORMAL);
        Color color = ImpactAnimation.resolveElementColor(element);
        spawnImpactEffect(x, y, type, color);
    }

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
                default -> {  }
            }
        }
    }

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

    private Elemental resolveEventElement(AnimationEvent event, TurnReport report) {
        if (event != null && report != null) {
            Skill skill = findSkillForAction(report, event.getSourceName());
            if (skill != null) {
                return skill.getElemental();
            }
        }
        return null;
    }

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

    public AnimationManager getAnimationManager() {
        return animationManager;
    }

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
