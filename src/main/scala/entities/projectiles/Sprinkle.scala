package entities.projectiles

import engine.GameWorld
import entities.Enemy
import entities.projectiles.ProjectileType.Sprinkle
import entities.towers.SprinkleGun

class Sprinkle(x: Double, y: Double, tower: SprinkleGun, target: Enemy, engine: GameWorld) extends Projectile(x, y, tower, target, Sprinkle, engine)
