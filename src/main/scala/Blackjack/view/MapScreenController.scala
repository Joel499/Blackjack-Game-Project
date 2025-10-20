package Blackjack.view
import Blackjack.util.MusicPlayer.ec
import Blackjack.MyApp
import Blackjack.util.MusicPlayer
import scalafx.application.Platform
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.control.{Alert, Button, Label}
import scalafx.scene.image.ImageView
import scalafx.stage.Stage
import scalafxml.core.macros.sfxml

import scala.concurrent.Future

@sfxml
class MapScreenController(val barMap: ImageView,
                          val spookyMap: ImageView,
                          val natureMap: ImageView,
                          val returnButton: Button,
                          val confirmButton: Button,
                          val barMapLabel: Label,
                          val spookyMapLabel: Label,
                          val natureMapLabel: Label,
                         ) {

  private var selectedMap: Option[ImageView] = None
  private val availableMaps: List[ImageView] = List(barMap, spookyMap, natureMap)
  private val labels: List[Label] = List(barMapLabel, spookyMapLabel, natureMapLabel)
  var dialogStage: Option[Stage] = None

  // Methods to set the selected map
  def selectMap1(): Unit = selectMap(barMap, barMapLabel)
  def selectMap2(): Unit = selectMap(spookyMap, spookyMapLabel)
  def selectMap3(): Unit = selectMap(natureMap, natureMapLabel)

  private def selectMap(map: ImageView, label: Label): Unit = {
    MusicPlayer.playMusic("/Sounds/ButtonPress2.mp3")

    selectedMap = Some(map)
    // Clear the 'selected' class from all icons
    availableMaps.foreach(_.styleClass.remove("selected"))
    labels.foreach(_.styleClass.remove("selectedLabels"))

    // Add the 'selected' class to the chosen icon
    // Remove hover effect for selected icon
    map.styleClass.add("selected")
    label.styleClass.add("selectedLabels")
  }

  // Method to handle the confirm button click
  def handleConfirmSelection(): Unit = {
    MusicPlayer.playMusic("/Sounds/ButtonPress.mp3")

    selectedMap match {
      case Some(`barMap`) =>
        MyApp.selectedMap = "bar"
        MyApp.showGameScreen()
        startGame()
      case Some(`spookyMap`) =>
        MyApp.selectedMap = "spooky"
        MyApp.showSpookyScreen()
        startGame()
      case Some(`natureMap`) =>
        MyApp.selectedMap = "nature"
        MyApp.showNatureScreen()
        startGame()
      case None =>
        val alert = new Alert(AlertType.Warning) {
          title = "No Map Selected"
          headerText = "You must select a map before confirming."
        }
        alert.dialogPane().getStylesheets.add(getClass.getResource("/styles.css").toExternalForm)

        alert.showAndWait()
    }
  }

  def startGame(): Unit = {
    // Show the game screen
    MyApp.showNewPlayerScreen()

    // Introduce a delay using Future
    Future {
      Thread.sleep(500) // Delay in milliseconds (e.g., 500 ms = 0.5 seconds)
      Platform.runLater(() => {
        MyApp.showBettingScreen()
      })
    }
  }

  def handleClose(): Unit = {
    dialogStage match {
      case Some(stage) => stage.close() // Close the dialog stage if it exists
      case None =>  println("Stage is not set. Unable to close.")
    }
  }
}

