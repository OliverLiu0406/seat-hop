import streamlit as st
import requests

left, center, right = st.columns([2,6,2])
with center:
    with st.form("sign_in_form"):
        st.subheader("Sign in")
        email = st.text_input("Email")
        raw_password = st.text_input("Password", type="password", max_chars=72, placeholder="Between 8 and 16 characters")
        st.divider()
        submitted = st.form_submit_button("Sign in", width="stretch", type="primary")
    if st.button("Don't have an account? Click to sign up", type="tertiary"):
        st.switch_page("views/sign_up.py")
    if submitted:
        if not email:
            st.error("Email cannot be empty")
        elif len(raw_password) < 8 or len(raw_password) > 16:
            st.error("Password must between 8 and 16")
        else:
            BASE_URL = st.secrets.get("BASE_URL", "http://localhost:8080")
            resp = requests.post(
                f"{BASE_URL}/api/users/login",
                json={"email":email, "password":raw_password}
            )
            if resp.ok:
                st.success("Login success!")
                st.session_state.token = resp.json()["token"];
                st.session_state.username = resp.json()["username"]
                st.session_state.role = resp.json()["role"]
                st.session_state.expiration = resp.json()["expiration"];
                st.rerun()
            else:
                st.error(resp.json()["message"])