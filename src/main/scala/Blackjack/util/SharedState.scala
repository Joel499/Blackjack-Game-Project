package Blackjack.util
import scalafx.beans.property.{DoubleProperty, IntegerProperty}

object SharedState {
  // The amount property that will be accessed globally
  private val _amount = new IntegerProperty(this, "amount", 0)
  private val _amount2 = new IntegerProperty(this, "amount2", 0)
  private val _amount3 = new IntegerProperty(this, "amount3", 0)

  // The current currentPlayer index property that will be accessed globally
  private val _currentPlayerIndex = new IntegerProperty(this, "currentPlayerIndex", 0)
  def currentPlayerIndex: IntegerProperty = _currentPlayerIndex

  def amount: IntegerProperty = _amount
  def amount2: IntegerProperty = _amount2
  def amount3: IntegerProperty = _amount3


  def getAmountForPlayer(index: Int): IntegerProperty = index match {
    case 0 => amount
    case 1 => amount2
    case 2 => amount3
    case _ => amount  // Default to amount if index is out of range
  }

  def setAmountForPlayer(index: Int, value: Int): Unit = {
    getAmountForPlayer(index).value = value
  }

  def setCurrentPlayerIndex(newIndex: Int): Unit = {
    _currentPlayerIndex.value = newIndex
  }

  // Method to reset all amounts to zero
  def resetAllAmounts(): Unit = {
    amount.value = 0
    amount2.value = 0
    amount3.value = 0
  }

  def getCurrentPlayerIndex: Int = _currentPlayerIndex.value
}




