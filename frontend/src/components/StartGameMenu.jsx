import React, { useState } from 'react';

const StartGameMenu = ({ onStartGame }) => {

    const [names, setNames] = useState({
        white: "Player White",
        black: "Player Black",
        red: "Player Red"
    });

    const handleChange = (e) => {
        setNames({ ...names, [e.target.name]: e.target.value });
    };

    const handleSubmit = (e) => {
        e.preventDefault();

        onStartGame(names);
    };

    return (
        <div style={styles.overlay}>
            <div style={styles.menuBox}>
                <h2 style={{color: '#333'}}>Game Setup</h2>
                <form onSubmit={handleSubmit} style={styles.form}>
                    <div style={styles.inputGroup}>
                        <label style={{color: 'grey'}}>White Name:</label>
                        <input name="white" value={names.white} onChange={handleChange} style={styles.input} />
                    </div>
                    <div style={styles.inputGroup}>
                        <label style={{color: 'black'}}>Black Name:</label>
                        <input name="black" value={names.black} onChange={handleChange} style={styles.input} />
                    </div>
                    <div style={styles.inputGroup}>
                        <label style={{color: '#c0392b'}}>Red Name:</label>
                        <input name="red" value={names.red} onChange={handleChange} style={styles.input} />
                    </div>
                    <button type="submit" style={styles.button}>Start Battle</button>
                </form>
            </div>
        </div>
    );
};

const styles = {
    overlay: { position: 'fixed', top:0, left:0, right:0, bottom:0, background: 'rgba(0,0,0,0.85)', display: 'flex', justifyContent: 'center', alignItems: 'center', zIndex: 100 },
    menuBox: { background: 'white', padding: '30px', borderRadius: '12px', width: '300px', textAlign: 'center' },
    form: { display: 'flex', flexDirection: 'column', gap: '15px' },
    inputGroup: { display: 'flex', flexDirection: 'column', textAlign: 'left' },
    input: { padding: '8px', fontSize: '16px', borderRadius: '4px', border: '1px solid #ccc' },
    button: { padding: '10px', background: '#2c3e50', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer', fontSize: '16px' }
};

export default StartGameMenu;