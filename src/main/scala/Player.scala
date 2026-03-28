class Player:

  var money: Int = 200
  var HP: Int = 10

  def takeDamage() = HP -= 1

  def spendMoney(amount: Int) = money -= amount

  def update() = ???
