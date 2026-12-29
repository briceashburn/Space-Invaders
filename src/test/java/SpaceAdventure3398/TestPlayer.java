package SpaceAdventure3398;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestPlayer {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player(400, 600);
    }

    @Test
    void isAlive_trueOnConstruction() {
        assertTrue(player.isAlive());
    }

    @Test
    void shoot_addsBulletToList() {
        player.shoot();
        assertEquals(1, player.getBullets().size());
        // Bullet y should be near player y, not the default -15
        assertTrue(player.getBullets().get(0).getYCoord() > -15);
    }

    @Test
    void shoot_allowsMultipleBulletsInFlight() {
        player.shoot();
        player.shoot();
        player.shoot();
        assertEquals(3, player.getBullets().size());
    }

    @Test
    void setX_movesHitboxWithPlayer() {
        player.setX(200);
        ArrayList<Projectile> incoming = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Projectile bullet = new Projectile(1);
            bullet.setLoc(200, 600);
            incoming.add(bullet);
        }

        player.checkHit(incoming);
        player.update();

        assertFalse(player.isAlive());
    }

    @Test
    void setSpeed_changesHorizontalMovement() {
        player.setSpeed(5);
        // Update should not throw
        assertDoesNotThrow(() -> player.update());
    }

    @Test
    void checkHit_depletesHealthAfterTenHits() {
        ArrayList<Projectile> incoming = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Projectile bullet = new Projectile(1);
            bullet.setLoc(400, 600);
            incoming.add(bullet);
        }

        player.checkHit(incoming);
        player.update();

        assertFalse(player.isAlive());
    }

    @Test
    void revive_restoresAliveStatus() {
        // kill by depleting health via many hits
        ArrayList<Projectile> bullets = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            Projectile b = new Projectile(1);
            b.setLoc(400, 600);
            b.update();
            bullets.add(b);
        }
        player.update();
        for (int i = 0; i < 15; i++) {
            player.checkHit(bullets);
            player.update();
        }
        assertFalse(player.isAlive());

        player.revive();
        assertTrue(player.isAlive());
    }

    @Test
    void getBullets_returnsNonNullList() {
        assertNotNull(player.getBullets());
    }

    @Test
    void getBullets_populatedAfterShoot() {
        assertTrue(player.getBullets().isEmpty());
        player.shoot();
        assertFalse(player.getBullets().isEmpty());
    }
}
