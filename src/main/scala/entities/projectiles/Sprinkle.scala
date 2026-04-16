package entities.projectiles

import engine.GameEngine
import entities.Enemy
import entities.projectiles.ProjectileType.Sprinkle
import entities.towers.SprinkleGun

class Sprinkle(x: Double, y: Double, tower: SprinkleGun, target: Enemy, engine: GameEngine) extends Projectile(x, y, tower, target, Sprinkle, engine)
