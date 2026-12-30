package SpaceAdventure3398;

import java.util.ArrayList;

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
        assertTrue(player.shoot());
        for (int i = 0; i < 9; i++) {
            player.update();
        }
        assertTrue(player.shoot());
        for (int i = 0; i < 9; i++) {
            player.update();
        }
        assertTrue(player.shoot());
        assertEquals(3, player.getBullets().size());
    }

    @Test
    void shootingIsRateLimitedAndRapidFireShortensTheCooldown() {
        assertTrue(player.shoot());
        assertFalse(player.shoot());

        player.collectPowerUp(PowerUp.Type.RAPID_FIRE);
        for (int i = 0; i < 9; i++) {
            player.update();
        }
        assertTrue(player.shoot());
        for (int i = 0; i < 3; i++) {
            player.update();
        }

        assertTrue(player.shoot());
    }

    @Test
    void timedPowerUpsExposeRemainingDurationForStatusBars() {
        player.collectPowerUp(PowerUp.Type.RAPID_FIRE);
        player.collectPowerUp(PowerUp.Type.SHIELD);

        assertEquals(Player.POWER_UP_DURATION_TICKS, player.getRapidFireTicks());
        assertEquals(Player.POWER_UP_DURATION_TICKS, player.getShieldTicks());

        player.update();

        assertEquals(Player.POWER_UP_DURATION_TICKS - 1, player.getRapidFireTicks());
        assertEquals(Player.POWER_UP_DURATION_TICKS - 1, player.getShieldTicks());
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
    void shieldAbsorbsHitsUntilItsDurationExpires() {
        player.collectPowerUp(PowerUp.Type.SHIELD);
        Projectile firstHit = new Projectile(1);
        firstHit.setLoc(400, 600);

        assertTrue(player.checkHit(new ArrayList<>(java.util.List.of(firstHit))));
        assertEquals(100, player.getHealth());

        for (int i = 0; i < 500; i++) {
            player.update();
        }
        Projectile laterHit = new Projectile(1);
        laterHit.setLoc(400, 600);
        player.checkHit(new ArrayList<>(java.util.List.of(laterHit)));

        assertEquals(90, player.getHealth());
    }

    @Test
    void healthPowerUpRestoresHealthButNeverExceedsMaximum() {
        Projectile hit = new Projectile(1);
        hit.setLoc(400, 600);
        player.checkHit(new ArrayList<>(java.util.List.of(hit)));
        assertEquals(90, player.getHealth());

        player.collectPowerUp(PowerUp.Type.HEALTH);
        player.collectPowerUp(PowerUp.Type.HEALTH);

        assertEquals(100, player.getHealth());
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
    void revive_clearsProjectilesFromPreviousLife() {
        player.shoot();
        player.kill();

        player.revive();

        assertTrue(player.getBullets().isEmpty());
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
