import axios from 'axios';

const API_URL = 'http://localhost:8080/api/game';

export const createGame = async () => {
    const response = await axios.post(`${API_URL}/create`);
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

// Inside src/api/gameService.js

// ... existing imports ...

export const getValidMoves = async (gameId, q, r, s) => {
    try {
        const response = await fetch('http://localhost:8080/api/game/valid-moves', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ gameId, q, r, s })
        });

        if (!response.ok) {
            throw new Error("Failed to fetch moves");
        }
        return await response.json(); // Returns array of hexes: [{q,r,s}, ...]
    } catch (error) {
        console.error("Error getting valid moves:", error);
        return []; // Return empty array on error so the app doesn't crash
    }
};