import scala.math.*

class Tower(val x: Double, val y: Double):
  var range: Double = 10
  var damage: Double = 10
  var projSpeed: Double = 1
  var fireRate: Int = 30 // In frames
  var reloadTime = 0
  var cost: Int = 100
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
  def shoot(enemy: Enemy) = // TODO: Update to feature obstacles
    enemy.takeDamage(damage)

  def upgrade() = ???

  def sell() = ???

  def directFire() = ???
