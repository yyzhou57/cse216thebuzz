import { render, fireEvent, screen } from '@testing-library/react';
import ProfilePage, { UserProfile } from '../src/components/UserInfo';
import React from 'react';

describe("UserInfo Component Logic", () => {
  let mockSetShowProfilePage: jasmine.Spy;
  let mockSetCurrentUser: jasmine.Spy;
  let user: UserProfile;

  beforeEach(() => {
    mockSetShowProfilePage = jasmine.createSpy("setShowProfilePage");
    mockSetCurrentUser = jasmine.createSpy("setCurrentUser");

    user = {
      userId: 1,
      name: "John Doe",
      email: "john@example.com",
      gender_identity: "Male",
      sexual_orientation: "Straight",
      note: "Hello world",
    };
  });

  it("should render user details", () => {
    render(
      <ProfilePage
        currentUser={user}
        setShowProfilePage={mockSetShowProfilePage}
        setCurrentUser={mockSetCurrentUser}
      />
    );

    expect(screen.getByText("Name: John Doe")).toBeTruthy();
    expect(screen.getByText("Email: john@example.com")).toBeTruthy();
    expect(screen.getByText("Gender Identity: Male")).toBeTruthy();
    expect(screen.getByText("Sexual Orientation: Straight")).toBeTruthy();
    expect(screen.getByText("Note: Hello world")).toBeTruthy();
  });

  it("should show form on Edit Profile click", () => {
    render(
      <ProfilePage
        currentUser={user}
        setShowProfilePage={mockSetShowProfilePage}
        setCurrentUser={mockSetCurrentUser}
      />
    );

    fireEvent.click(screen.getByText("Edit Profile"));
    expect(screen.getByText("Save Changes")).toBeTruthy();
    expect(screen.getByText("Cancel")).toBeTruthy();
  });

  it("should trigger setShowProfilePage(false) on Exit click", () => {
    render(
      <ProfilePage
        currentUser={user}
        setShowProfilePage={mockSetShowProfilePage}
        setCurrentUser={mockSetCurrentUser}
      />
    );

    fireEvent.click(screen.getByText("Exit"));
    expect(mockSetShowProfilePage).toHaveBeenCalledWith(false);
  });

  it("should initialize state with currentUser fields", () => {
    const { getByText, rerender } = render(
      <ProfilePage
        currentUser={user}
        setShowProfilePage={mockSetShowProfilePage}
        setCurrentUser={mockSetCurrentUser}
      />
    );

    // Change the user and re-render
    const updatedUser = { ...user, gender_identity: "Other" };
    rerender(
      <ProfilePage
        currentUser={updatedUser}
        setShowProfilePage={mockSetShowProfilePage}
        setCurrentUser={mockSetCurrentUser}
      />
    );

    fireEvent.click(screen.getByText("Edit Profile"));
    const genderInput = screen.getByLabelText("Gender Identity:") as HTMLInputElement;
    expect(genderInput.value).toBe("Other");
  });
});
