package Blackjack.view

import scalafx.scene.control.Button
import scalafx.stage.Stage
import scalafxml.core.macros.sfxml

@sfxml
class RulesScreenController( private val returnButton: Button) {

  var dialogStage: Option[Stage] = None

  def handleClose(): Unit = {
    dialogStage match {
      case Some(stage) => stage.close() // Close the dialog stage if it exists
      case None =>  println("Stage is not set. Unable to close.")
    }
  }

}
