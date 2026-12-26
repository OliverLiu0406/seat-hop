import streamlit as st
import time

#init a new session_state_token
#This variable is used to store user's Token
if "token" not in st.session_state:
    st.session_state.token = None

if "username" not in st.session_state:
    st.session_state.username = None

if "role" not in st.session_state:
    st.session_state.role = None

if "expiration" not in st.session_state:
    st.session_state.expiration = 0

@st.dialog("Session expired", dismissible=False)
def token_expired_notification():
    st.write("Your session has expired. Please sign in again.")
    if st.button("Sign in", type="primary", width="stretch"):
        st.session_state.token = None
        st.session_state.expiration = None
        st.rerun()

#check if token expired automatically
@st.fragment(run_every="30s")
def check_expiration():
    if st.session_state.token:
        if time.time() >= st.session_state.expiration:
            token_expired_notification()

#page List
sign_in = st.Page("views/sign_in.py", title="Sign in", url_path="sign_in")
sign_up = st.Page("views/sign_up.py", title="Sign up", url_path="sign_up")
dashboard = st.Page("views/dashboard.py", title="dashboard", url_path="dashboard")

#Redirect to appropriate page
if st.session_state.token is None:
    pg = st.navigation([sign_in, sign_up], position="hidden")
else:
    check_expiration()
    pg = st.navigation([dashboard])

pg.run()