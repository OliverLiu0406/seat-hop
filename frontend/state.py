import streamlit as st
import model as m

def init_state():
    if "page" not in st.session_state:
        st.session_state.page = m.Page.SIGN_IN

def go_to(page):
    st.session_state.page = page