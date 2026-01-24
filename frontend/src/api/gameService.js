import axios from 'axios';

const API_URL = 'http://localhost:8080/api/game';

// UPDATED: Now accepts playerData object
export const createGame = async (playerData) => {
    // Sends: { white: "Alice", black: "Bob", red: "Charlie" }
    const response = await axios.post(`${API_URL}/create`, playerData);
    return response.data;
};

export const getGameState = async (gameId) => {
    const response = await axios.get(`${API_URL}/${gameId}`);
    return response.data;
};

export const makeMove = async (gameId, moveData) => {
    const response = await axios.post(`${API_URL}/move`, {
        gameId,
        ...moveData
    });
    return response.data;
};

export const getValidMoves = async (gameId, q, r, s) => {
    try {
        const response = await fetch(`${API_URL}/valid-moves`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ gameId, q, r, s })
        });
        if (!response.ok) throw new Error("Failed");
        return await response.json();
    } catch (error) {
        console.error("Error getting valid moves:", error);
        return [];
    }
};