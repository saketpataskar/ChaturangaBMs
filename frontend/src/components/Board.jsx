import React, { useState, useEffect } from 'react';
import { HexGrid, Layout, Hexagon, Text } from 'react-hexgrid';
// 1. ADD IMPORT HERE
import { createGame, getGameState, makeMove, getValidMoves } from '../api/gameService';
import './board.css';

const Board = () => {
    const [gameId, setGameId] = useState(null);
    const [gameState, setGameState] = useState(null);
    const [selectedHex, setSelectedHex] = useState(null);

    // 2. ADD STATE HERE
    const [validMoves, setValidMoves] = useState([]);

    useEffect(() => {
        const initGame = async () => {
            try {
                const response = await createGame();
                if (typeof response === 'object') {
                    setGameState(response);
                    // If your backend object has the ID, save it: setGameId(response.gameId);
                } else {
                    setGameId(response);
                    const state = await getGameState(response);
                    setGameState(state);
                }
            } catch (error) {
                console.error("Failed to connect to backend:", error);
            }
        };
        initGame();
    }, []);

    const onHexClick = async (hex) => {
        // --- CASE A: Select a Piece ---
        if (!selectedHex) {
            if (hex.pieceColor === gameState.currentPlayer) {
                setSelectedHex(hex);

                // 3. FETCH VALID MOVES HERE
                try {
                    const moves = await getValidMoves(gameId, hex.q, hex.r, hex.s);
                    console.log("Valid moves:", moves);
                    setValidMoves(moves || []);
                } catch (e) {
                    console.error(e);
                }
            }
        }
        // --- CASE B: Move or Deselect ---
        else {
            // If clicking the same piece, deselect it
            if (hex.q === selectedHex.q && hex.r === selectedHex.r) {
                setSelectedHex(null);
                setValidMoves([]); // Clear highlights
                return;
            }

            try {
                const moveResponse = await makeMove(gameId, {
                    playerId: gameState.currentPlayer,
                    fromQ: selectedHex.q, fromR: selectedHex.r, fromS: selectedHex.s,
                    toQ: hex.q, toR: hex.r, toS: hex.s
                });

                if (moveResponse.valid) {
                    setGameState((prev) => ({
                        ...prev,
                        board: moveResponse.boardState,
                        currentPlayer: getNextPlayer(prev.currentPlayer)
                    }));
                } else {
                    alert("Invalid Move: " + moveResponse.message);
                }
            } catch (e) {
                console.error("Move failed:", e);
                alert("Move failed! Check console.");
            }

            // 4. RESET STATE AFTER MOVE ATTEMPT
            setSelectedHex(null);
            setValidMoves([]);
        }
    };

    const getNextPlayer = (current) => {
        if (current === 'WHITE') return 'BLACK';
        if (current === 'BLACK') return 'RED';
        return 'WHITE';
    };

    const getPieceSymbol = (type, color) => {
        if (!type) return "";
        const symbols = {
            WHITE: { KING: "♔", QUEEN: "♕", ROOK: "♖", BISHOP: "♗", KNIGHT: "♘", PAWN: "♙" },
            BLACK: { KING: "♚", QUEEN: "♛", ROOK: "♜", BISHOP: "♝", KNIGHT: "♞", PAWN: "♟" },
            RED:   { KING: "♚", QUEEN: "♛", ROOK: "♜", BISHOP: "♝", KNIGHT: "♞", PAWN: "♟" }
        };
        return symbols[color]?.[type] || "?";
    };

    if (!gameState) return <div style={{color:'white', textAlign:'center', marginTop:'20%'}}>Connecting to Server...</div>;

    return (
        <div className="game-container">
            <h2 style={{ position: 'absolute', top: '20px', color: 'white', zIndex: 10 }}>
                Current Turn: {gameState.currentPlayer}
            </h2>

            <HexGrid width="100%" height="100%" viewBox="-60 -60 120 120">
                <Layout size={{ x: 5, y: 5 }} flat={false} spacing={1.1} origin={{ x: 0, y: 0 }}>

                    {gameState.board.map((cell, i) => {
                        // 5. CHECK IF CELL IS A VALID MOVE
                        const isTarget = validMoves.some(m => m.q === cell.q && m.r === cell.r);

                        return (
                            <Hexagon
                                key={i}
                                q={cell.q} r={cell.r} s={cell.s}
                                className={`
                                    cell 
                                    ${selectedHex && selectedHex.q === cell.q && selectedHex.r === cell.r ? 'selected' : ''}
                                    ${isTarget ? 'valid-move' : ''} 
                                    ${cell.pieceColor ? cell.pieceColor.toLowerCase() : ''} 
                                `}
                                onClick={() => onHexClick(cell)}
                            >
                                <Text>{getPieceSymbol(cell.pieceType, cell.pieceColor)}</Text>
                            </Hexagon>
                        );
                    })}

                </Layout>
            </HexGrid>
        </div>
    );
};

export default Board;