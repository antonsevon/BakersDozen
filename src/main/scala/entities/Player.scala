package entities

import map.Tile

class Player:
  var money: Int = 500
  var HP: Int = 10
  
  // Defines if the player is alive 
  def isAlive = HP > 0

  // Handles player's damage taking
  def takeDamage() = HP -= 1

  // Handles player's money spending 
  def spendMoney(amount: Int) = money -= amount
  
  // Handles player's money getting
  def getMoney(enemy: Enemy) =
    if !enemy.isAlive then
      money += enemy.reward