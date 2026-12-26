import React, { useState } from 'react';
import Board from './components/Board';
import StartGameMenu from './components/StartGameMenu';
import { createGame, getGameState } from './api/gameService';
import './components/board.css'; // Keep your global styles

function App() {
    const [gameId, setGameId] = useState(null);
    const [gameState, setGameState] = useState(null);
    const [inGame, setInGame] = useState(false);

    // This function runs when the user clicks "Start" in the menu
    const handleStart = async (playerNames) => {
        try {
            // 1. Create the game with the names
            const newGameId = await createGame(playerNames);
            setGameId(newGameId);

            // 2. Load the initial state (which now includes the names)
            const initialGameState = await getGameState(newGameId);
            setGameState(initialGameState);

            // 3. Switch to the Board view
            setInGame(true);
        } catch (error) {
            console.error("Error starting game:", error);
            alert("Could not start game. Is the Backend running?");
        }
    };

    return (
        <div className="App">
            {!inGame ? (
                //Show the Menu
                <StartGameMenu onStartGame={handleStart} />
            ) : (
                //Show the Board (Pass data down)
                <Board
                    gameId={gameId}
                    gameState={gameState}
                    setGameState={setGameState}
                />
            )}
        </div>
    );
}

export default App;