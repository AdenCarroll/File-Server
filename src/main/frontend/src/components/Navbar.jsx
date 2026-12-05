
import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Collapse,
  Navbar,
  NavbarToggler,
  NavbarBrand,
  Nav,
  NavItem,
  NavLink,
  UncontrolledDropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  NavbarText,
} from 'reactstrap';

export default function MyNavbar(args) {
  const [isOpen, setIsOpen] = useState(false);

  const toggle = () => setIsOpen(!isOpen);

  return (
      <Navbar color="dark" dark expand="md" className="fixed-top w-100"{...args}>
        <NavbarBrand href="/">
        </NavbarBrand>
        <NavbarToggler onClick={toggle} />
        <Collapse isOpen={isOpen} navbar>
          <Nav className="me-auto" navbar>
            <NavItem>
              <NavLink tag={Link} to="/"><span className="lead">Home Page</span></NavLink>
            </NavItem>
            <NavItem>
              <NavLink tag={Link} to="/signIn">
                <span className="lead">Login</span>
              </NavLink>
            </NavItem>
            <NavItem>
              <NavLink tag={Link} to="/signUp">
                <span className="lead">Sign Up</span>
              </NavLink>
            </NavItem>
            <NavItem>
              <NavLink tag={Link} to="/upload">
                <span className="lead">Upload</span>
              </NavLink>
            </NavItem>
            <NavItem>
              <NavLink tag={Link} to="/files">
                <span className="lead">View Files</span>
              </NavLink>
            </NavItem>
            <NavItem>
              <NavLink tag={Link} to="/Account">
                <span className="lead">Account</span>
              </NavLink>
            </NavItem>
            </Nav>
            <Nav className="ms-auto" navbar>
            </Nav>
        </Collapse>
      </Navbar>
  );
}