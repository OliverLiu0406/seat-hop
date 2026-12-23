import streamlit as st
import requests

from views import sign_up
from views import sign_in
import state as s
import model as m

s.init_state()

PAGES = {
    m.Page.SIGN_IN: sign_in.show,
    m.Page.SIGN_UP: sign_up.show
}

PAGES[st.session_state.page]()
