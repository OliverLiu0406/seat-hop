import streamlit as st
import requests

left, center, right = st.columns([2,6,2])
with center:
    with st.form("sign_up_form"):
        st.subheader("Sign up")
        email = st.text_input("Email")
        raw_password_1 = st.text_input("Password", type="password", max_chars=72, placeholder="Between 8 and 16 characters")
        raw_password_2 = st.text_input("Confirm Password", type="password", max_chars=72, placeholder="Re-enter the password")
        st.divider()
        submitted = st.form_submit_button("Sign up", width="stretch", type="primary")
    if st.button("Have an account? Click to sign in", type="tertiary"):
        st.switch_page("views/sign_in.py")
    if submitted:
        if not email:
            st.error("Email cannot be empty")
        elif len(raw_password_1) < 8 or len(raw_password_1) > 16:
            st.error("Password must between 8 and 16")
        elif raw_password_1 != raw_password_2:
            st.error("Password Not Match")
        else:
            BASE_URL = st.secrets.get("BASE_URL", "http://localhost:8080")
            resp = requests.post(
                f"{BASE_URL}/api/users/register",
                json={"email":email, "password":raw_password_1}
            )
            if resp.ok:
                st.success("Register success!")
                st.session_state.token = resp.json()["token"];
                st.session_state.username = resp.json()["username"]
                st.session_state.role = resp.json()["role"]
                st.session_state.expiration = resp.json()["expiration"];
                st.rerun()
            else:
                st.error(resp.json()["message"])