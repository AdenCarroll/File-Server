import { useState, useContext } from 'react';
import { FormGroup, Label, Input } from 'reactstrap';
import { AuthContext } from '../contexts/AuthProvider.jsx';
import '../App.css';
import { useNavigate } from "react-router-dom";
import zxcvbn from 'zxcvbn';

export default function SignUp() {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [age, setAge] = useState('');
  const [sex, setSex] = useState('');
  const [race, setRace] = useState('');
  const navigate = useNavigate();

  const {signUp} = useContext(AuthContext);

  const strengthLabels = ['Very Weak', 'Weak', 'Fair', 'Good', 'Strong'];
  const strengthColors = ['red', 'orangered', 'orange', 'blue', 'green'];

  async function handleSubmit(e) {
    e.preventDefault();

    const signUpData = { 
      name: name,
      email: email,
      age: age ? parseInt(age, 10) : null,
      sex: sex,
      race: race,
      lastLogin: new Date().toISOString(),
      googleId: null,
      password: password
    };

    try {
      const response = await signUp(signUpData);
      console.log("Sign up successful:", response);
      alert("Sign up successful! Please login.")
      navigate("/signIn")
    } catch (error) {
      console.error("Sign up failed:", error);
    }
  };

  const result = zxcvbn(password);

  return (
    <div
      className="myContainer"
      style={{
        backgroundColor: '#ccc',
        paddingTop: '150px',
        minHeight: '100vh',
        width: '100%',
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
      }}
    >
      <div className="header" style={{ marginTop: '40px' }} />
      <div className="text">
        <h1 className="display-1 animated-heading">Sign Up</h1>
      </div>
      <div className="underline" />

      <form
        onSubmit={handleSubmit}
        className="inputs"
        style={{
          margin: '20px',
          width: '400px',
          backgroundColor: 'white',
          padding: '20px',
          borderRadius: '10px',
          boxShadow: '0 4px 10px rgba(0, 0, 0, 0.58)'
        }}
      >
        <div className="input">
          <input
            type="text"
            placeholder="Name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            style={{ width: '100%', padding: '10px' }}
            required
          />
        </div>

        <div className="input" style={{ marginTop: '15px' }}>
          <input
            type="email"
            placeholder="Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            style={{ width: '100%', padding: '10px' }}
            required
          />
        </div>

        <div className="input" style={{ marginTop: '15px' }}>
          <input
            type="password"
            placeholder="Password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            style={{ width: '100%', padding: '10px' }}
            required
          />
          {password && (
            <div style={{
              marginTop: '5px',
              color: strengthColors[zxcvbn(password).score],
              fontWeight: 'bold'
            }}>
            Password Strength: {strengthLabels[zxcvbn(password).score]}
            </div>
          )}
        </div>

        <div className="input" style={{ marginTop: '15px' }}>
          <input
            type="number"
            placeholder="Age"
            value={age}
            onChange={(e) => setAge(e.target.value)}
            style={{ width: '100%', padding: '10px' }}
            required
          />
        </div>

        <FormGroup style={{ marginTop: '15px' }}>
          <Label for="sexSelect"><span className="lead">Sex</span></Label>
          <Input
            id="sexSelect"
            name="sex"
            type="select"
            value={sex}
            onChange={(e) => setSex(e.target.value)}
            required
          >
            <option value="">Select...</option>
            <option>Male</option>
            <option>Female</option>
            <option>Prefer not to say</option>
          </Input>
        </FormGroup>

        <FormGroup style={{ marginTop: '15px' }}>
          <Label for="raceSelect"><span className="lead">Race</span></Label>
          <Input
            id="raceSelect"
            name="race"
            type="select"
            value={race}
            onChange={(e) => setRace(e.target.value)}
            required
          >
            <option value="">Select...</option>
            <option>White</option>
            <option>Black</option>
            <option>Hispanic</option>
            <option>Asian</option>
            <option>American Indian</option>
            <option>Other</option>
            <option>Prefer not to say</option>
          </Input>
        </FormGroup>

        <div className="submit-container" style={{ marginTop: '30px' }}>
          <button
            type="submit"
            className="login-button"
          >
            <span className="lead">Sign Up</span>
          </button>
        </div>
      </form>
    </div>
  );
}
