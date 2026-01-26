import React, { useState } from 'react';
import { HexGrid, Layout, Hexagon, Text } from 'react-hexgrid';
import { makeMove, getValidMoves } from '../api/gameService';
import './board.css';

const Board = ({ gameId, gameState, setGameState }) => {
    const [selectedHex, setSelectedHex] = useState(null);
    const [validMoves, setValidMoves] = useState([]);

    const getCellColorClass = (q, r) => {
        const mod = (((q - r) % 3) + 3) % 3;
        switch (mod) {
            case 0: return 'grid-color-0';
            case 1: return 'grid-color-1';
            case 2: return 'grid-color-2';
            default: return 'grid-color-1';
        }
    };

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
        const symbols = {
            WHITE: {
                KING: "♔", QUEEN: "♕", ROOK: "♖", BISHOP: "♗", KNIGHT: "♘",
                PAWN: "♙", SUPER_PAWN: "♙"
            },
            BLACK: {
                KING: "♚", QUEEN: "♛", ROOK: "♜", BISHOP: "♝", KNIGHT: "♞",
                PAWN: "♟", SUPER_PAWN: "♟"
            },
            RED:   {
                KING: "♚", QUEEN: "♛", ROOK: "♜", BISHOP: "♝", KNIGHT: "♞",
                PAWN: "♟", SUPER_PAWN: "♟"
            }
        };
        return symbols[color]?.[type] || "?";
    };

    const getTurnColor = (player) => {
        if (player === 'WHITE') return '#ffffff';
        if (player === 'BLACK') return '#888888';
        if (player === 'RED') return '#ff3333';
        return '#fff';
    };

    const getCurrentName = () => {
        if (gameState.currentPlayer === 'WHITE') return gameState.whitePlayerName;
        if (gameState.currentPlayer === 'BLACK') return gameState.blackPlayerName;
        if (gameState.currentPlayer === 'RED') return gameState.redPlayerName;
        return gameState.currentPlayer;
    };

    if (!gameState) return <div style={{color:'white', textAlign:'center', marginTop:'20%'}}>Loading Board...</div>;

    return (
        <div className="game-container">
            <div className="board-section">
                <HexGrid width="120%" height="120%" viewBox="-80 -80 160 160">
                    <Layout size={{ x: 4.2, y: 4.2 }} flat={false} spacing={1.02} origin={{ x: 0, y: 0 }}>
                        {gameState.board.map((cell, i) => {
                            const isTarget = validMoves.some(m => m.q === cell.q && m.r === cell.r);

                            // AUTOMATION: Generate Unique ID
                            const hexId = `hex-${cell.q}-${cell.r}-${cell.s}`;

                            const isSuperPawn = cell.pieceType === 'SUPER_PAWN';

                            return (
                                <Hexagon
                                    key={i}
                                    // AUTOMATION: Add ID prop
                                    id={hexId}
                                    q={cell.q} r={cell.r} s={cell.s}
                                    className={`
                                        cell
                                        ${getCellColorClass(cell.q, cell.r)}
                                        ${selectedHex && selectedHex.q === cell.q && selectedHex.r === cell.r ? 'selected' : ''}
                                        ${isTarget ? 'valid-move' : ''}
                                        ${cell.pieceColor ? cell.pieceColor.toLowerCase() : ''}
                                        ${cell.pieceType ? 'has-piece' : ''} 
                                        ${isSuperPawn ? 'super-pawn' : ''}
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

            {/* 2. RIGHT SIDE: THE SIDEBAR */}
            <div className="sidebar">
                <h3 style={{ marginBottom: '10px', color: '#aaa', textTransform: 'uppercase', letterSpacing: '1px' }}>Current Turn</h3>

                {/* AUTOMATION: Added ID "current-turn-name" to this H1 */}
                <h1
                    id="current-turn-name"
                    style={{ marginTop: '0', marginBottom: '40px', color: getTurnColor(gameState.currentPlayer), fontSize: '2.5rem' }}
                >
                    {getCurrentName()}
                </h1>

                <div style={{ display: 'flex', flexDirection: 'column', gap: '20px', width: '100%' }}>
                    {/* White Player Row */}
                    <div style={{ display: 'flex', alignItems: 'center', opacity: gameState.currentPlayer === 'WHITE' ? 1 : 0.5 }}>
                        <div style={{ width: '12px', height: '12px', borderRadius: '50%', background: '#fff', marginRight: '15px' }}></div>
                        <span style={{ fontSize: '1.1rem', fontWeight: 'bold' }}>{gameState.whitePlayerName}</span>
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center', opacity: gameState.currentPlayer === 'BLACK' ? 1 : 0.5 }}>
                        <div style={{ width: '12px', height: '12px', borderRadius: '50%', background: '#444', border: '1px solid #777', marginRight: '15px' }}></div>
                        <span style={{ fontSize: '1.1rem', fontWeight: 'bold' }}>{gameState.blackPlayerName}</span>
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center', opacity: gameState.currentPlayer === 'RED' ? 1 : 0.5 }}>
                        <div style={{ width: '12px', height: '12px', borderRadius: '50%', background: '#ff3333', marginRight: '15px' }}></div>
                        <span style={{ fontSize: '1.1rem', fontWeight: 'bold' }}>{gameState.redPlayerName}</span>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Board;