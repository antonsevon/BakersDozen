package entities.projectiles

import engine.GameEngine
import entities.Enemy
import entities.projectiles.ProjectileType.FlourBomb
import entities.towers.FlourMortar
import utilities.*

import scala.math.hypot

class FlourBomb(x: Double, y: Double, tower: FlourMortar, target: Enemy, engine: GameEngine) extends Projectile(x, y, tower, target, FlourBomb, engine):
  animationFrames = Seq(flourBomb1, flourBomb2, flourBomb3, flourBomb4)

  // Handles hitting possible multiple enemies
  override def hitEnemy() =
    val impactX = target.x
    val impactY = target.y

    super.hitEnemy()

    val splashTargets = engine.enemies.filter( other =>
      other != target && other.isAlive && hypot(other.x - impactX, other.y - impactY) <= tower.splashRadius
    )
    splashTargets.foreach( _.takeDamage(tower.damage / 1.2) )