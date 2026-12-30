package SpaceAdventure3398;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestEnemyManager {

    private EnemyManager manager;

    @BeforeEach
    void setUp() {
        manager = new EnemyManager();
    }

    @Test
    void allDead_trueWhenNoAliensCreated() {
        assertTrue(manager.allDead());
    }

    @Test
    void allDead_falseAfterMakeAliens() {
        manager.makeAliens(0);
        assertFalse(manager.allDead());
    }

    @Test
    void killAllAliens_clearsAlienList() {
        manager.makeAliens(0);
        assertFalse(manager.allDead());
        manager.killAllAliens();
        assertTrue(manager.allDead());
    }

    @Test
    void killAllAliens_clearsAlienBullets() {
        manager.makeAliens(0);
        manager.killAllAliens();
        assertTrue(manager.getAlienBullets().isEmpty());
    }

    @Test
    void makeAliens_createsExpectedCountAtDifficultyZero() {
        manager.makeAliens(0);
        // difficulty 0 → 30 + 0 = 30 aliens
        assertFalse(manager.allDead());
        assertEquals(30, manager.getAlienBullets().size());
    }

    @Test
    void alienReversingAtRightEdgeDoesNotImmediatelyReverseAgain() {
        ImageIcon sprite = new ImageIcon(new BufferedImage(50, 50, BufferedImage.TYPE_INT_ARGB));
        Alien alien = new Alien(manager.sWidth - 55, 10, sprite);

        assertTrue(alien.reachedScreenBounds());

        alien.reverseDirection();

        assertFalse(alien.reachedScreenBounds());
    }

    @Test
    void alienReversingAtLeftEdgeDoesNotImmediatelyReverseAgain() {
        ImageIcon sprite = new ImageIcon(new BufferedImage(50, 50, BufferedImage.TYPE_INT_ARGB));
        Alien alien = new Alien(-5, 10, sprite);
        alien.reverseDirection();

        assertTrue(alien.reachedScreenBounds());

        alien.reverseDirection();

        assertFalse(alien.reachedScreenBounds());
    }

    @Test
    void eachWaveCanAccelerateWhenFewerThanFiveAliensRemain() {
        manager.makeAliens(0);
        manager.aliens.subList(4, manager.aliens.size()).clear();
        manager.update();
        assertInstanceOf(AlienMovementFast.class, manager.aliens.get(0).movement);

        manager.killAllAliens();
        manager.makeAliens(0);
        manager.aliens.subList(4, manager.aliens.size()).clear();
        manager.update();

        assertInstanceOf(AlienMovementFast.class, manager.aliens.get(0).movement);
    }

    @Test
    void checkHit_removesAlienAndBulletAndAddsScore() {
        manager.makeAliens(0);
        Alien alien = manager.aliens.get(0);
        Projectile projectile = new Projectile(2);
        projectile.setLoc(alien.getXCoord(), alien.getYCoord());

        assertTrue(manager.checkHit(projectile));

        assertEquals(29, manager.aliens.size());
        assertEquals(29, manager.getAlienBullets().size());
        assertEquals(10, manager.getScore());
    }

    @Test
    void collectedPowerUpAppliesItsEffectAndIsRemoved()
    {
        Player player = new Player(100, 100);
        Projectile hit = new Projectile(1);
        hit.setLoc(100, 100);
        player.checkHit(new java.util.ArrayList<>(java.util.List.of(hit)));
        manager.powerUps.add(new PowerUp(PowerUp.Type.HEALTH, 100, 100));

        assertTrue(manager.collectPowerUps(player));

        assertEquals(100, player.getHealth());
        assertTrue(manager.powerUps.isEmpty());
    }

    @Test
    void resetScore_setsScoreToZero() {
        manager.getScore(); // access before update
        manager.resetScore();
        assertEquals(0, manager.getScore());
    }

    @Test
    void getScore_initiallyZero() {
        assertEquals(0, manager.getScore());
    }

    @Test
    void getAlienBullets_notNullAfterInit() {
        assertNotNull(manager.getAlienBullets());
    }

    @Test
    void getAlienBullets_emptyBeforeMakeAliens() {
        assertTrue(manager.getAlienBullets().isEmpty());
    }
}
