package Blackjack.view

import Blackjack.MyApp
import Blackjack.util.MusicPlayer
import scalafxml.core.macros.sfxml
import scalafx.application.Platform
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future

@sfxml
class StartGameController() {

  def getStart(): Unit = {
    MusicPlayer.playMusic("/Sounds/ButtonPress.mp3")
    MyApp.showMapSelectorScreen()

  }

  def getRules(): Unit = {
    MyApp.showRules()

  }

  def getLeaderboard(): Unit = {
    MyApp.showLeaderboardScreen()
  }

  def handleClose(): Unit = {
    // Stop playback before exiting if necessary
    MusicPlayer.stopPlayback("/Sounds/button.mp3")
    System.exit(0)
  }

}
