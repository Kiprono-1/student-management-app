const express = require('express');
const cors = require('cors');
const path = require('path');
const mysql = require('mysql2');

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

// Serve static HTML web portal
app.use(express.static(path.join(__dirname, 'public')));

// Create MySQL connection pool (Using 127.0.0.1 forces IPv4 to prevent ETIMEDOUT on Windows)
const pool = mysql.createPool({
    host: '127.0.0.1',
    user: 'root',
    password: '',
    waitForConnections: true,
    connectionLimit: 10,
    queueLimit: 0
});

const db = pool.promise();

// Initialize Database & Table
async function initDatabase() {
    try {
        await db.execute('CREATE DATABASE IF NOT EXISTS student_management');
        await db.execute('USE student_management');
        await db.execute(`
            CREATE TABLE IF NOT EXISTS students (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(255) NOT NULL,
                reg_number VARCHAR(100) NOT NULL UNIQUE,
                email VARCHAR(255) NOT NULL,
                phone VARCHAR(50) NOT NULL,
                gender VARCHAR(50) NOT NULL,
                course VARCHAR(255) NOT NULL,
                year VARCHAR(50) NOT NULL
            )
        `);
        console.log('Connected and initialized local MySQL database successfully!');
    } catch (err) {
        console.error('MySQL Connection Error:', err.message);
        console.log('Make sure XAMPP / MySQL service is running!');
    }
}

initDatabase();

// GET all students
app.get('/api/students', async (req, res) => {
    try {
        const [rows] = await db.execute('SELECT id, name, reg_number AS regNumber, email, phone, gender, course, year FROM students ORDER BY id DESC');
        res.json(rows);
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
});

// GET search students
app.get('/api/students/search', async (req, res) => {
    try {
        const keyword = req.query.keyword || '';
        const query = `
            SELECT id, name, reg_number AS regNumber, email, phone, gender, course, year
            FROM students
            WHERE name LIKE ? OR reg_number LIKE ?
            ORDER BY id DESC
        `;
        const searchPattern = `%${keyword}%`;
        const [rows] = await db.execute(query, [searchPattern, searchPattern]);
        res.json(rows);
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
});

// POST add new student
app.post('/api/students', async (req, res) => {
    try {
        const { name, regNumber, email, phone, gender, course, year } = req.body;

        if (!name || !regNumber || !email || !phone || !gender || !course || !year) {
            return res.status(400).json({ success: false, message: 'All fields are required.' });
        }

        const query = `
            INSERT INTO students (name, reg_number, email, phone, gender, course, year)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        `;

        const [result] = await db.execute(query, [name, regNumber, email, phone, gender, course, year]);

        res.status(201).json({
            success: true,
            message: 'Student added successfully!',
            student: { id: result.insertId, name, regNumber, email, phone, gender, course, year }
        });
    } catch (err) {
        if (err.code === 'ER_DUP_ENTRY') {
            return res.status(409).json({ success: false, message: 'Registration number already exists!' });
        }
        res.status(500).json({ success: false, message: err.message });
    }
});

// PUT update student
app.put('/api/students/:id', async (req, res) => {
    try {
        const studentId = req.params.id;
        const { name, regNumber, email, phone, gender, course, year } = req.body;

        const query = `
            UPDATE students
            SET name = ?, reg_number = ?, email = ?, phone = ?, gender = ?, course = ?, year = ?
            WHERE id = ?
        `;

        const [result] = await db.execute(query, [name, regNumber, email, phone, gender, course, year, studentId]);

        if (result.affectedRows === 0) {
            return res.status(404).json({ success: false, message: 'Student record not found.' });
        }

        res.json({
            success: true,
            message: 'Student updated successfully!',
            student: { id: parseInt(studentId), name, regNumber, email, phone, gender, course, year }
        });
    } catch (err) {
        if (err.code === 'ER_DUP_ENTRY') {
            return res.status(409).json({ success: false, message: 'Registration number already exists!' });
        }
        res.status(500).json({ success: false, message: err.message});
    }
});

// DELETE student
app.delete('/api/students/:id', async (req, res) => {
    try {
        const studentId = req.params.id;
        const [result] = await db.execute('DELETE FROM students WHERE id = ?', [studentId]);

        if (result.affectedRows === 0) {
            return res.status(404).json({ success: false, message: 'Student record not found.' });
        }

        res.json({ success: true, message: 'Student deleted successfully!' });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
});

// Fallback to index.html
app.get('*', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

// Start Express Server
app.listen(PORT, '0.0.0.0', () => {
    console.log(`Server listening on http://0.0.0.0:${PORT}`);
});
