package Blackjack.util

object DetermineWinnerLogic {

  def determineWinner(playerTotal: Int, dealerTotal: Int): Int = {
    if (playerTotal > dealerTotal) 1
    else if (playerTotal < dealerTotal) 2
    else 3
  }
}
