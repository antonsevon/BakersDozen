import TowerType.{BasicTower, TestTower}

import scala.math.*

enum TowerType(val baseRange: Double, val baseDamage: Double, val cost: Int):
  case BasicTower extends TowerType(50, 50, 100)
  case TestTower extends TowerType(10, 10, 100)

trait Tower(val x: Double, val y: Double, val towerType: TowerType, val enemies: Seq[Enemy]):
  var range: Double = towerType.baseRange
  var damage: Double = towerType.baseDamage
  var cost: Int = towerType.cost
  var projSpeed: Double = 1
  var fireRate: Int = 30 // In frames
  var reloadTime = 0
  var level: Int = 1 // 1-3

  // Updates stuff :)
  def update(enemies: Seq[Enemy]) =
    if reloadTime > 0 then
      reloadTime -= 1
    else
      val target = findTargetEnemy(enemies) // TODO: Update with obstacle targeting

      target.foreach( target =>
        shoot(target)
        reloadTime = fireRate
      )

  // Calculates the target enemy
  def findTargetEnemy(enemies: Seq[Enemy]): Option[Enemy] =
    val targetEnemy = enemies.find( enemy =>
      hypot( (enemy.x - x), (enemy.y - y) ) <= range
    )
    targetEnemy

  // Shoots at the enemy
  def shoot(enemy: Enemy) = // TODO: Update to feature obstacles, add firerate constriction
    enemy.takeDamage(damage)

  // def upgrade(): Unit

  // def sell(): Unit

  // def directFire(): Unit

end Tower

class BasicTower(x: Double, y: Double, enemies: Seq[Enemy]) extends Tower(x, y, BasicTower, enemies)

class TestTower(x: Double, y: Double, enemies: Seq[Enemy]) extends Tower(x, y, TestTower, enemies)