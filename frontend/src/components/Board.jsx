import React, { useState, useEffect } from 'react';
import { HexGrid, Layout, Hexagon, Text } from 'react-hexgrid';
import { createGame, getGameState, makeMove, getValidMoves } from '../api/gameService';
import './board.css';

const Board = () => {
    const [gameId, setGameId] = useState(null);
    const [gameState, setGameState] = useState(null);
    const [selectedHex, setSelectedHex] = useState(null);
    const [validMoves, setValidMoves] = useState([]);

    // Helper to determine the 3-color pattern based on coordinates
    const getCellColorClass = (q, r) => {
        // This formula creates a repeating 3-color pattern
        const mod = (((q - r) % 3) + 3) % 3;
        switch (mod) {
            case 0: return 'cell-white';
            case 1: return 'cell-grey';
            case 2: return 'cell-black';
            default: return 'cell-grey';
        }
    };

    useEffect(() => {
        const initGame = async () => {
            try {
                const response = await createGame();
                if (typeof response === 'object') {
                    setGameState(response);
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
        if (!selectedHex) {
            if (hex.pieceColor === gameState.currentPlayer) {
                setSelectedHex(hex);
                try {
                    const moves = await getValidMoves(gameId, hex.q, hex.r, hex.s);
                    setValidMoves(moves || []);
                } catch (e) { console.error(e); }
            }
        } else {
            if (hex.q === selectedHex.q && hex.r === selectedHex.r) {
                setSelectedHex(null);
                setValidMoves([]);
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
            }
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

        // --- FIX: FORCE SOLID SYMBOLS FOR EVERYONE ---

        const symbols = {
            // Notice: WHITE now uses the same Solid symbols as BLACK/RED
            WHITE: { KING: "♚", QUEEN: "♛", ROOK: "♜", BISHOP: "♝", KNIGHT: "♞", PAWN: "♟" },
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
                {/* spacing={1.0} makes the hexes touch for a seamless pattern */}
                <Layout size={{ x: 5, y: 5 }} flat={false} spacing={1.0} origin={{ x: 0, y: 0 }}>
                    {gameState.board.map((cell, i) => {
                        const isTarget = validMoves.some(m => m.q === cell.q && m.r === cell.r);
                        // Determine color class based on coordinates
                        const colorClass = getCellColorClass(cell.q, cell.r);

                        return (
                            <Hexagon
                                key={i}
                                q={cell.q} r={cell.r} s={cell.s}
                                className={`
                                    cell
                                    ${colorClass}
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