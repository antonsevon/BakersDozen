import scalafx.scene.paint.Color

class HealthBar(host: Enemy):
  val padding: Double = Config.tileSize / 12
  val arc: Double = Config.tileSize / 10
  val bgWidth: Double = Config.tileSize / 1.4
  val bgHeight: Double = Config.tileSize / 8
  val progrWidth = bgWidth - padding
  val bgOffsetX: Double = (Config.tileSize - bgWidth) / 2

  val maxHP: Double = currentHP

  def currentHP: Double =
    host match
      case enemy: Enemy => enemy.getHP
      case _ => 0.0

  def ratio: Double = currentHP / maxHP

  def newWidth(): Double =
    progrWidth * ratio
    /* val potWidth = width * ratio - padding
    if potWidth > padding then
      width * ratio - padding
    else potWidth + padding */

