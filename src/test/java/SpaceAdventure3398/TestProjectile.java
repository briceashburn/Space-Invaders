package SpaceAdventure3398;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TestProjectile {

    @Test
    void setLocUpdatesCollisionBoundsImmediately() {
        Projectile projectile = new Projectile(2);

        projectile.setLoc(100, 200);

        assertEquals(100, projectile.getPBox().x);
        assertEquals(200, projectile.getPBox().y);
    }

    @Test
    void updateKeepsCollisionBoundsAlignedWithProjectile() {
        Projectile projectile = new Projectile(2);
        projectile.setLoc(100, 200);

        projectile.update();

        assertEquals(100, projectile.getPBox().x);
        assertEquals(188, projectile.getPBox().y);
    }
}
