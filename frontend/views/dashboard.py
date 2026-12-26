import streamlit as st
import requests

@st.dialog(" ")
def change_username():
    new_username = st.text_input("Enter new username")
    if st.button("Submit"):
        if len(new_username) > 12:
            st.warning("Username cannot longer than 12 letters")
        elif len(new_username) < 0:
            st.warning("Username cannot be empty")
        else:
            BASE_URL = st.secrets.get("BASE_URL", "http://localhost:8080")
            resp = requests.patch(
                f"{BASE_URL}/api/users/me",
                headers={"Authorization": f"Bearer {st.session_state.token}"},
                json={"newUsername": new_username}
            )
            if resp.ok:
                st.session_state.username = resp.json()["username"]
                st.rerun()
            else:
                st.error(resp.json()["message"])

with st.sidebar:
    st.write(f"Hello {st.session_state.username}")
    if st.button("Change username"):
        change_username()

    if st.button("Sign Out", type="primary"):
        st.session_state.token = None
        st.rerun()