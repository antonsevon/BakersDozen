package entities.projectiles

import engine.GameEngine
import entities.Enemy
import entities.projectiles.ProjectileType.Pin
import entities.towers.RollingPin
import utilities.*

class Pin(startX: Double, startY: Double, tower: RollingPin, target: Enemy, engine: GameEngine) extends Projectile(startX, startY, tower, target, Pin, engine):
  val (targetX, targetY) = (target.x, target.y)
  val angle = Math.atan2(targetY - startY, targetX - startX)
  val velocityX = Math.cos(angle) * speed
  val velocityY = Math.sin(angle) * speed

  animationFrames = Seq(pin1, pin2, pin3, pin4)

  // Defines if the projectile is currently colliding with an enemy
  def colliding(enemy: Enemy): Boolean =
    Math.hypot(enemy.x - x, enemy.y - y) < Config.tileSize / 2

  // Updates the projectile movement and enemy hitting logic
  override def updateProjectile() =
    x += velocityX
    y += velocityY

    engine.enemies.foreach( enemy =>
      if hitEnemies.size < 6 && !hitEnemies.contains(enemy) && colliding(enemy) then
        enemy.takeDamage(tower.damage)
        hitEnemies += enemy
    )

    if x < 0 || x > Config.defaultWidth || y < 0 || y > Config.defaultHeight then
      atGoal = true
