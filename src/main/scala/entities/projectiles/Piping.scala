package entities.projectiles

import engine.GameEngine
import entities.Enemy
import entities.projectiles.ProjectileType.Piping
import entities.towers.PipingBag

class Piping(x: Double, y: Double, tower: PipingBag, target: Enemy, engine: GameEngine) extends Projectile(x, y, tower, target, Piping, engine):
  var effectClock: Int = 0

  // Updates the projectile and also adds a slowing effect on the target upon hitting it
  override def update(): Unit =
    super.update()

    if atGoal then
      target.applySlowing(tower.effectAmount, tower.effectTime)
