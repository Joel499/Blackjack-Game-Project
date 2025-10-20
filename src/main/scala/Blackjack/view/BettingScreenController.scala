package Blackjack.view

import Blackjack.MyApp
import Blackjack.MyApp.{player1, player2, player3}
import Blackjack.model.Player
import Blackjack.util.{GameStart, MusicPlayer, SharedState}
import scalafx.beans.binding.Bindings
import scalafx.beans.property.IntegerProperty
import scalafx.scene.control.{Button, Label, Slider}
import scalafx.scene.layout.AnchorPane
import scalafx.stage.Stage
import scalafxml.core.macros.sfxml



@sfxml
class BettingScreenController( private var moneyLabel1: Label,
                               private var moneyLabel2: Label,
                               private var moneyLabel3: Label,
                               private var minButton1: Button,
                               private var maxButton1: Button,
                               private var minButton2: Button,
                               private var maxButton2: Button,
                               private var minButton3: Button,
                               private var maxButton3: Button,
                               private var betAmountLabel1: Label,
                               private var betAmountLabel2: Label,
                               private var betAmountLabel3: Label,
                               private var betSlider1: Slider,
                               private var betSlider2: Slider,
                               private var betSlider3: Slider,
                               private var betButton: Button,
                               private var player1BettingScreen: AnchorPane,
                               private var player2BettingScreen: AnchorPane,
                               private var player3BettingScreen: AnchorPane,
                               private var rootPane: AnchorPane

                             ) {
  private var minBet = false
  private var maxBet = false
  private val minButtons = Seq(minButton1, minButton2, minButton3)
  private val maxButtons = Seq(maxButton1, maxButton2, maxButton3)
  var dialogStage: Option[Stage] = None
  var playerCurrentIndex: Int = SharedState.currentPlayerIndex.value
  var allPlayers: List[Player] = MyApp.players


  def setPlayer(): Unit = {
    MusicPlayer.playMusic("/Sounds/PlaceYourBets.mp3")

    // Bind the moneyLabel to currentPlayer's money property
    moneyLabel1.text <== Bindings.createStringBinding(
      () => f"${player1.name.value}'s Money: ${player1.money.value}",
      player1.name,player1.money
    )
    moneyLabel2.text <== Bindings.createStringBinding(
      () => f"${player2.name.value}'s Money: ${player2.money.value}",
      player2.name,player2.money)

    moneyLabel3.text <== Bindings.createStringBinding(
      () => f"${player3.name.value}'s Money: ${player3.money.value}",
      player3.name,player3.money)
  }

  // Action to place a bet
  def handleMinBetAction(): Unit = {
    MusicPlayer.playMusic("/Sounds/ButtonPress2.mp3")

    if (maxBet) {
      allPlayers(playerCurrentIndex).money.value += 500
    }

    val minBetAmount = 10

    if (allPlayers(playerCurrentIndex).placeBet(minBetAmount)) {
      SharedState.setAmountForPlayer(playerCurrentIndex, minBetAmount) // Update the shared amount
      println(s"Bet placed: ${minBetAmount}")
      disableMinBet()
      minBet = true

    } else {
      println("Not enough money")
    }
  }

  def handleMaxBetAction(): Unit = {
    MusicPlayer.playMusic("/Sounds/ButtonPress2.mp3")
    if (minBet){
     allPlayers(playerCurrentIndex).money.value += 10
    }
    val maxBetAmount = 500

    if (allPlayers(playerCurrentIndex).placeBet(maxBetAmount)) {
      SharedState.setAmountForPlayer(playerCurrentIndex, maxBetAmount) // Update the shared amount
      println(s"Bet placed: ${maxBetAmount}")
      disableMaxBet()
      maxBet = true
    } else {
      println("Not enough money")
    }
  }

  def returnBets(): Unit = {
    if (minBet) {
      allPlayers(playerCurrentIndex).money.value += 10
      minBet = false
    }
    if (maxBet) {
      allPlayers(playerCurrentIndex).money.value += 500
      maxBet = false
    }
    enableBothBetButtons(playerCurrentIndex)
  }

  def handleBet(): Unit = {
    MusicPlayer.playMusic("/Sounds/ButtonPress.mp3")

    dialogStage match {
      case Some(stage) => stage.close() // Close the dialog stage if it exists
      case None => println("Stage is not set. Unable to close.")
    }
    setOnBetComplete()
  }

  private def disableBetButtons(playerIndex: Int, disableMin: Boolean): Unit = {

    // Iterate through each button for min and max
    minButtons.zipWithIndex.foreach { case (button, index) =>
      button.disable = index == playerIndex && disableMin
    }

    maxButtons.zipWithIndex.foreach { case (button, index) =>
      button.disable = index == playerIndex && !disableMin
    }
  }

  private def disableMinBet(): Unit = {
    disableBetButtons(playerCurrentIndex, disableMin = true)
  }

  private def disableMaxBet(): Unit = {
    disableBetButtons(playerCurrentIndex, disableMin = false)
  }

  private def enableBothBetButtons(playerIndex: Int): Unit = {
    // Enable both min and max buttons for the specified player index
    minButtons(playerIndex).disable = false
    maxButtons(playerIndex).disable = false
  }

    private def setOnBetComplete(): Unit = {
    // Trigger the callback when betting is complete
    // and notify the game service
      GameStart.startGame()
    }

  betAmountLabel1.text <== Bindings.createStringBinding(
    () => f"Your Bet: ${SharedState.getAmountForPlayer(playerCurrentIndex).value}",
    SharedState.getAmountForPlayer(playerCurrentIndex))

  betSlider1.valueProperty().addListener((_, _,newValue) => {
    SharedState.setAmountForPlayer(playerCurrentIndex, newValue.intValue())
  })

  val betAmount: IntegerProperty = SharedState.getAmountForPlayer(playerCurrentIndex)
  betAmount <==> betSlider1.value
  player1.betAmount = betAmount

  def betPlayer2(): Unit = {
    MusicPlayer.playMusic("/Sounds/ButtonPress.mp3")
    if (!minBet && !maxBet) {allPlayers(playerCurrentIndex).money.value -= SharedState.getAmountForPlayer(playerCurrentIndex).value}
    playerCurrentIndex += 1
    print(allPlayers(playerCurrentIndex).name.value)
    print(SharedState.currentPlayerIndex.value)
    player2BettingScreen.disable = false
    player1BettingScreen.disable = true
    minBet = false
    maxBet = false

    betAmountLabel2.text <== Bindings.createStringBinding(
      () => f"Your Bet: ${SharedState.getAmountForPlayer(playerCurrentIndex).value}",
      SharedState.getAmountForPlayer(playerCurrentIndex))

    betSlider2.valueProperty().addListener((_, _,newValue) => {
      SharedState.setAmountForPlayer(playerCurrentIndex, newValue.intValue())
    })
    val betAmount = SharedState.getAmountForPlayer(playerCurrentIndex)
    betAmount <==> betSlider2.value
    player2.betAmount = betAmount
  }

  def betPlayer3(): Unit = {
    MusicPlayer.playMusic("/Sounds/ButtonPress.mp3")
    if (!minBet && !maxBet) {allPlayers(playerCurrentIndex).money.value -= SharedState.getAmountForPlayer(playerCurrentIndex).value}
    playerCurrentIndex += 1
    player3BettingScreen.disable = false
    player2BettingScreen.disable = true
    minBet = false
    maxBet = false

    betAmountLabel3.text <== Bindings.createStringBinding(
      () => f"Your Bet: ${SharedState.getAmountForPlayer(playerCurrentIndex).value}",
      SharedState.getAmountForPlayer(playerCurrentIndex))

    betSlider3.valueProperty().addListener((_, _,newValue) => {
      SharedState.setAmountForPlayer(playerCurrentIndex, newValue.intValue())
    })
    val betAmount = SharedState.getAmountForPlayer(playerCurrentIndex)
    betAmount <==> betSlider3.value
    player3.betAmount = betAmount
  }

  def applyMapStyle(mapType: String): Unit = {
    // Clear previous styles and classes
    rootPane.getStylesheets.clear()
    rootPane.getStyleClass.removeAll("bar-map", "spooky-map", "nature-map")

    // Add the general stylesheet
    rootPane.getStylesheets.add(getClass.getResource("/styles.css").toExternalForm)

    // Add specific class based on the map type
    mapType match {
      case "bar" => rootPane.getStyleClass.add("bar-bet-map")
      case "spooky" => rootPane.getStyleClass.add("spooky-bet-map")
      case "nature" => rootPane.getStyleClass.add("nature-bet-map")
      case _ => rootPane.getStyleClass.add("")
    }
  }
}