package Blackjack.view
import Blackjack.model.Player
import scalafx.beans.value.ObservableValue
import scalafx.scene.control.{TableColumn, TableView}
import scalafx.collections.ObservableBuffer
import scalafx.stage.Stage
import scalafxml.core.macros.sfxml
import scalikejdbc.{DB, scalikejdbcSQLInterpolationImplicitDef}

@sfxml
class LeaderboardController(
                             private var leaderboardTable: TableView[Player],
                             private var rankColumn: TableColumn[Player, Number],
                             private var playerNameColumn: TableColumn[Player, String],
                             private var moneyColumn: TableColumn[Player, Number],
                             private var handsPlayedColumn: TableColumn[Player, Number]
                           ) {

  var dialogStage: Option[Stage] = None

  def initialize(): Unit = {
    // Bind the columns to the Player properties
    rankColumn.cellValueFactory = { cellData: TableColumn.CellDataFeatures[Player, Number] =>
      cellData.value.rank.asInstanceOf[ObservableValue[Number, Number]] // Ensure rank is defined in Player
    }
    playerNameColumn.cellValueFactory = { cellData: TableColumn.CellDataFeatures[Player, String] =>
      cellData.value.name
    }
    moneyColumn.cellValueFactory = { cellData: TableColumn.CellDataFeatures[Player, Number] =>
      cellData.value.money.asInstanceOf[ObservableValue[Number, Number]]
    }
    handsPlayedColumn.cellValueFactory = { cellData: TableColumn.CellDataFeatures[Player, Number] =>
      cellData.value.handsPlayed.asInstanceOf[ObservableValue[Number, Number]]
    }

    val players: ObservableBuffer[Player] = loadLeaderboardData()

    // Sort players by money in descending order
    val sortedPlayers = players.sortBy(-_.money.value.intValue())

    // Assign ranks based on sorted order
    sortedPlayers.zipWithIndex.foreach { case (player, index) =>
      player.rank.value = index + 1
    }

    leaderboardTable.items = sortedPlayers

  }

  private def loadLeaderboardData(): ObservableBuffer[Player] = {
    val players = ObservableBuffer[Player]()
    DB readOnly { implicit session =>
      sql"SELECT name, money, handsPlayed FROM player"
        .map(rs => {
          val player = new Player() // Instantiate with default constructor
          player.name.value = rs.string("name")
          player.money.value = rs.int("money")
          player.handsPlayed.value = rs.int("handsPlayed")
          player.rank.value = 0 // Default rank value
          player
        }).list.apply().foreach(players += _)
    }
    players
  }

  def handleClose(): Unit = {
    dialogStage match {
      case Some(stage) => stage.close() // Close the dialog stage if it exists
      case None =>  println("Stage is not set. Unable to close.")
    }
  }
}
