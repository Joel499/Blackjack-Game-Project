package Blackjack.view

import Blackjack.MyApp
import Blackjack.model.Player
import Blackjack.util.{MusicPlayer, SharedState}
import Blackjack.util.SharedState.{currentPlayerIndex, getCurrentPlayerIndex, setCurrentPlayerIndex}
import scalafx.beans.binding.Bindings
import scalafx.scene.control.{Label, TextField}
import scalafx.scene.image.ImageView
import scalafx.stage.Stage
import scalafxml.core.macros.sfxml
import scalafx.scene.layout.AnchorPane


@sfxml
class NewPlayerScreenController(var textField: TextField,
                                var playerLabel: Label,
                                var icon1: ImageView,
                                var icon2: ImageView,
                                var icon3: ImageView,
                                var rootPane: AnchorPane){

  var player: Player = MyApp.players(getCurrentPlayerIndex)  // Reference to the player
  var dialogStage: Option[Stage] = None
  private val availableIcons: List[ImageView] = List(icon1, icon2, icon3)
  var allPlayers: List[Player] = MyApp.players

  textField.text <==> player.name
  playerLabel.text <== Bindings.createStringBinding(
    () => f"Player ${SharedState.currentPlayerIndex.value + 1}",
    SharedState.currentPlayerIndex)

  private def selectIcon(icon: ImageView): Unit = {
    MusicPlayer.playMusic("/Sounds/ButtonPress2.mp3")
    player.setIcon(icon)
    // Clear the 'selected' class from all icons
    availableIcons.foreach(_.styleClass.remove("selected"))
    // Add the 'selected' class to the chosen icon
    // Remove hover effect for selected icon

    icon.styleClass.add("selected")

    println(s"${icon.id} selected for ${player.name.value}")
  }

  def selectIcon1(): Unit = selectIcon(icon1)
  def selectIcon2(): Unit = selectIcon(icon2)
  def selectIcon3(): Unit = selectIcon(icon3)

  def applyMapStyle(mapType: String): Unit = {
    // Clear previous styles and classes
    rootPane.getStylesheets.clear()
    rootPane.getStyleClass.removeAll("bar-map", "spooky-map", "nature-map")

    // Add the general stylesheet
    rootPane.getStylesheets.add(getClass.getResource("/styles.css").toExternalForm)

    // Add specific class based on the map type
    mapType match {
      case "bar" => rootPane.getStyleClass.add("bar-map")
      case "spooky" => rootPane.getStyleClass.add("spooky-map")
      case "nature" => rootPane.getStyleClass.add("nature-map")
      case _ => rootPane.getStyleClass.add("default-map")
    }
  }



  def handleConfirm(): Unit = {
    MusicPlayer.playMusic("/Sounds/ButtonPress.mp3")

    if (player.getIcon.isEmpty) {
      println("Please select an icon before confirming.")
      return
    }

    currentPlayerIndex.value += 1
    if (currentPlayerIndex.value < 3) {
      MyApp.showNewPlayerScreen()
      dialogStage match {
        case Some(stage) => stage.close() // Close the dialog stage if it exists
        case None => println("Stage is not set. Unable to close.")
      }
      println(player.name.value)
    } else {
      dialogStage match {
        case Some(stage) => stage.close() // Close the dialog stage if it exists
        case None => println("Stage is not set. Unable to close.")
      }
      setCurrentPlayerIndex(0) // Reset the index after all players are set up
    }
  }
}