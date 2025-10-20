package Blackjack.util

object GameStart {
  private var onStartGame: Option[() => Unit] = None

  def setOnStartGame(callback: () => Unit): Unit = {
    onStartGame = Some(callback)
  }

  def startGame(): Unit = {
    onStartGame.foreach(callback => callback())
  }
}
