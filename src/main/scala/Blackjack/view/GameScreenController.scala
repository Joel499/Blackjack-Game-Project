package Blackjack.view
import Blackjack.MyApp.{player1, player2, player3}
import Blackjack.util.SharedState.{currentPlayerIndex, getCurrentPlayerIndex, setCurrentPlayerIndex}
import Blackjack.util.{MusicPlayer, SharedState}
import scalafx.beans.binding.Bindings
import scalafx.scene.control.{Alert, Button, ButtonType, Label}
import scalafx.scene.image.{Image, ImageView}
import scalafx.scene.input.{DragEvent, MouseEvent}
import scalafx.scene.layout.Pane
import scalafxml.core.macros.sfxml
import scalafx.scene.control.Alert.AlertType

@sfxml
class GameScreenController(cardImageView: ImageView,
                          cardImageView1: ImageView,
                          cardImageView2: ImageView,
                          cardImageView3: ImageView,
                          cardImageView4: ImageView,
                          cardImageView5: ImageView,
                          cardImageView6: ImageView,
                          cardImageView7: ImageView,
                          cardImageView8: ImageView,
                          cardImageView9: ImageView,
                          cardImageView10: ImageView,
                          cardImageView11: ImageView,
                          cardImageView12: ImageView,
                          cardImageView13: ImageView,
                          cardImageView14: ImageView,
                          player1Icon: ImageView,
                          player2Icon: ImageView,
                          player3Icon: ImageView,
                          dealerCardImageView: ImageView,
                          dealerCardImageView1: ImageView,
                          dealerCardImageView2: ImageView,
                          dealerCardImageView3: ImageView,
                          dealerCardImageView4: ImageView,
                          bustImage: ImageView,
                          coinsRaining: ImageView,
                          faceDownCard: ImageView,
                          hitButton: Button,
                          standButton: Button,
                          doubleDownButton: Button,
                          runButton: Button,
                          betAmount1: Label,
                          betAmount2: Label,
                          betAmount3: Label,
                          moneyLabel2: Label,
                          chip1: ImageView,
                          chip2: ImageView,
                          chip3: ImageView,
                          chip4: ImageView,
                          chip5: ImageView,
                          player2Chip1: ImageView,
                          player2Chip2: ImageView,
                          player2Chip3: ImageView,
                          player2Chip4: ImageView,
                          player2Chip5: ImageView,
                          player3Chip1: ImageView,
                          player3Chip2: ImageView,
                          player3Chip3: ImageView,
                          player3Chip4: ImageView,
                          player3Chip5: ImageView,
                          chip10: Pane,
                          chip20: Pane,
                          chip30: Pane,
                          chip40: Pane,
                          chip50: Pane,
                          dropper: Pane,
                          standImage: ImageView,
                          hitImage: ImageView,
                          doubleImage: ImageView,
                          runImage: ImageView,
                          player1Arrow: ImageView,
                          player2Arrow: ImageView,
                          player3Arrow: ImageView,
                          val moneyLabelPlayer2: Label,
                          val moneyLabelPlayer3: Label
                         ) extends MapController (cardImageView,
  cardImageView1,
  cardImageView2,
  cardImageView3,
  cardImageView4,
  cardImageView5,
  cardImageView6,
  cardImageView7,
  cardImageView8,
  cardImageView9,
  cardImageView10,
  cardImageView11,
  cardImageView12,
  cardImageView13,
  cardImageView14,
  player1Icon,
  player2Icon,
  player3Icon,
  dealerCardImageView,
  dealerCardImageView1,
  dealerCardImageView2,
  dealerCardImageView3,
  dealerCardImageView4,
  bustImage,
  coinsRaining,
  faceDownCard,
  hitButton,
  standButton,
  doubleDownButton,
  runButton,
  betAmount1,
  betAmount2,
  betAmount3,
  moneyLabel2,
  chip1,
  chip2,
  chip3,
  chip4,
  chip5,
  player2Chip1,
  player2Chip2,
  player2Chip3,
  player2Chip4,
  player2Chip5,
  player3Chip1,
  player3Chip2,
  player3Chip3,
  player3Chip4,
  player3Chip5,
  chip10,
  chip20,
  chip30,
  chip40,
  chip50,
  dropper,
  standImage,
  hitImage,
  doubleImage,
  runImage,
  player1Arrow,
  player2Arrow,
  player3Arrow
){


  def updateMoney(): Unit = {
    // Assuming getCurrentPlayerIndex is a method that returns the current player index
    getCurrentPlayerIndex match {
      case 0 =>
        moneyLabel2.text <== Bindings.createStringBinding(
          () => f"${player1.name.value}'s Money: ${player1.money.value}",
          player1.money
        )
        moneyLabelPlayer3.visible = false
        moneyLabel2.visible = true
      case 1 =>
        moneyLabelPlayer2.text <== Bindings.createStringBinding(
          () => f"${player2.name.value}'s Money: ${player2.money.value}",
          player2.money
        )
        moneyLabel2.visible = false
        moneyLabelPlayer2.visible = true

      case 2 =>
        moneyLabelPlayer3.text <== Bindings.createStringBinding(
          () => f"${player3.name.value}'s Money: ${player3.money.value}",
          player3.money
        )
        moneyLabelPlayer2.visible = false
        moneyLabelPlayer3.visible = true

      case _ =>
        // Handle any unexpected cases if needed
        println("Unexpected player index")
    }
  }

  override def handleDragDetected(event: MouseEvent): Unit = {
    super.handleDragDetected(event)
    // Add Game specific behavior here
    println("Game drag detected")
  }

  override def handleDragOver(event: DragEvent): Unit = {
    super.handleDragOver(event)
    // Add Game specific behavior here
    println("Game drag over")
  }

  override def handleDragDropped(event: DragEvent): Unit = {
    super.handleDragDropped(event)
    // Add Game specific behavior here
    println("Game drag dropped")
  }

  override def handleHitAction(): Unit = {
    super.handleHitAction()
    updateMoney()
    // Add Game specific hit action logic here
    println("Game hit action handled")
  }

  override def handleStandAction(): Unit = {

    super.handleStandAction()
    // Add Game specific stand action logic here
    println("Game stand action handled")
    updateMoney()
  }

  override def handleDoubleDownAction(): Unit = {
    super.handleDoubleDownAction()
    // Add Game specific double down logic here
    println("Game double down action handled")
    updateMoney()
  }

  override def handleRunAction(): Unit = {

    if (currentPlayer.hand.size == 2 && currentPlayer.handTotal <= 10) {
      MusicPlayer.playMusic("/Sounds/PlayerRuns.mp3")
      runImage.image = new Image(getClass.getResourceAsStream("/Images/Run.gif"))
      runImage.visible = true // Make the ImageView visible

      // Hide the ImageView after the GIF plays (2500ms delay for a 2-second GIF)
      delayedUpdate(() => runImage.visible = false, 2500)

      currentPlayer.addWinnings(SharedState.amount.value)

      // Notify the player that they have run
      val alert = new Alert(AlertType.Information) {
        title = "Player Runs"
        headerText = s"Player ${currentPlayerIndex.value + 1} has chosen to run!"
        contentText = "You have ran and gained your money back!."
        buttonTypes = Seq(ButtonType.OK)
      }
      updatePlayerDisplay()
      alert.dialogPane().getStylesheets.add(getClass.getResource("/styles.css").toExternalForm)
      alert.dialogPane().getStyleClass.add("custom-alert")
      alert.showAndWait()


    } else if (currentPlayer.hand.size > 2) {
      // Hand size is more than 2
      val alert = new Alert(AlertType.Warning) {
        title = "Cannot Run"
        headerText = "You can't run with more than 2 cards!"
        contentText = "Please ensure you have exactly 2 cards to run."
        buttonTypes = Seq(ButtonType.OK)
        dialogPane().getStyleClass.add("alert-dialog-pane") // Apply custom CSS class
      }
      alert.dialogPane().getStylesheets.add(getClass.getResource("/styles.css").toExternalForm)
      alert.dialogPane().getStyleClass.add("custom-alert")
      alert.showAndWait()

    } else if (currentPlayer.handTotal > 10) {
      // Hand total is greater than 10
      val alert = new Alert(AlertType.Warning) {
        title = "Cannot Run"
        headerText = "You can't run with a hand total greater than 10!"
        contentText = s"Your current hand total is ${currentPlayer.handTotal}."
        buttonTypes = Seq(ButtonType.OK)
        dialogPane().getStyleClass.add("alert-dialog-pane") // Apply custom CSS class
      }
      alert.dialogPane().getStylesheets.add(getClass.getResource("/styles.css").toExternalForm)
      alert.dialogPane().getStyleClass.add("custom-alert")
      alert.showAndWait()
    }
  }

  override def gameStart(): Unit = {
    updateMoney()
    super.gameStart()

    // Add Game specific game start logic here
    println("Game game started")
  }

  override def handleExit(): Unit = {
    super.handleExit()
  }

}