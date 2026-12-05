import { useState, useContext, useEffect } from 'react';
import '../App.css';
import { AuthContext } from '../contexts/AuthProvider.jsx';
import { useNavigate } from 'react-router-dom';

export default function Home() {
    const { currentUser, isAuthenticated } = useContext(AuthContext);
    const navigate = useNavigate();
    return (
        <>
        <div className="myContainer">
            <div className="home-header">
                {isAuthenticated ? (
                    // logged in view
                    <>
                        <h1 className="display-1 animated-heading" style={{marginTop: '150px'}}>
                            Welcome, {currentUser?.userInfo?.name}!
                        </h1>
                        <div style={{ display: 'flex', gap: '20px', justifyContent: 'center' }}>
                            <button className="login-button" onClick={() => navigate('/files')}>View Files</button>
                            <button className="login-button" onClick={() => navigate('/upload')}>Upload Files</button>
                        </div>
                    </>
                ) : (
                    // logged out view
                    <>
                        <h1 className="display-1 animated-heading" style={{marginTop: '150px'}}>
                            Welcome to FileServer!
                        </h1>
                        <p className="lead">Sign in to upload and manage your files.</p>
                        <button className="login-button"onClick={() => navigate('/signin')}>Sign In</button>
                    </>
                )}
            </div>
        </div> 
        </>
    )
}