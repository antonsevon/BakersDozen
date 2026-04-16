package entities

import entities.Enemy
import map.Tile

class Player():

  var money: Int = 500
  var HP: Int = 10
  
  def isAlive = HP > 0

  def takeDamage() = HP -= 1

  def spendMoney(amount: Int) = money -= amount
  
  def getMoney(target: Enemy | Tile) =
    target match {
      case enemy: Enemy   => 
        if !enemy.isAlive then
          money += enemy.reward
      case obstacle: Tile => ???
      case _              => ()
    }

  def update() = ???
