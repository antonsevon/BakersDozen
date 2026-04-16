package ui

import entities.Enemy
import utilities.*

class HealthBar(enemy: Enemy):
  val padding: Double = Config.tileSize / 12
  val arc: Double = Config.tileSize / 10
  val bgWidth: Double = Config.tileSize / 1.4
  val bgHeight: Double = Config.tileSize / 8
  val progrWidth = bgWidth - padding
  val bgOffsetX: Double = (Config.tileSize - bgWidth) / 2
  val maxHP: Double = currentHP

  // Returns the current hp of the enemy
  def currentHP: Double =
    enemy match
      case enemy: Enemy => enemy.getHP
      case _ => 0.0

  // Calculates the ratio between the current hp and the max hp for progress bar
  def ratio: Double = currentHP / maxHP

  // Calculates the new width of the progress bar
  def newWidth(): Double = progrWidth * ratio
