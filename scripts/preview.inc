// Desktop smoke test only. Capture the frame before buffer swap.
if (SDL_getenv("PVZ_PREVIEW")) {
    static Uint64 next = 0;
    if (SDL_GetTicks() >= next) {
        next = SDL_GetTicks() + 100;
        int w=0,h=0;
        SDL_GetWindowSizeInPixels(mApp->mWindow.get(), &w, &h);
        std::vector<unsigned char> data(w*h*4);
        glReadPixels(0,0,w,h,GL_RGBA,GL_UNSIGNED_BYTE,data.data());
        if (auto f = std::fopen("frame.tmp","wb")) {
            std::fprintf(f,"%d %d\n",w,h);
            std::fwrite(data.data(),1,data.size(),f);
            std::fclose(f);
            std::rename("frame.tmp","frame.raw");
        }
        if (auto f=std::fopen("tap.txt","r")) {
            int x,y;
            if (std::fscanf(f,"%d%d",&x,&y)==2) {
                SDL_Event e{};
                auto id=SDL_GetWindowID(mApp->mWindow.get());
                if (x<0) {
                    e.type=SDL_EVENT_KEY_DOWN;
                    e.key.windowID=id;
                    e.key.key=y;
                    e.key.down=true;
                    SDL_PushEvent(&e);
                    e.type=SDL_EVENT_KEY_UP;
                    e.key.down=false;
                    SDL_PushEvent(&e);
                } else {
                    e.type=SDL_EVENT_MOUSE_MOTION;
                    e.motion.windowID=id;
                    e.motion.x=x; e.motion.y=y;
                    SDL_PushEvent(&e);
                    e={};
                    e.type=SDL_EVENT_MOUSE_BUTTON_DOWN;
                    e.button.windowID=id;
                    e.button.button=SDL_BUTTON_LEFT;
                    e.button.clicks=1;
                    e.button.down=true;
                    e.button.x=x; e.button.y=y;
                    SDL_PushEvent(&e);
                    e.type=SDL_EVENT_MOUSE_BUTTON_UP;
                    e.button.down=false;
                    SDL_PushEvent(&e);
                }
            }
            std::fclose(f);
            std::remove("tap.txt");
        }
    }
}