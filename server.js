
const express = require("express");
const jwt = require("jsonwebtoken");
const bcrypt = require("bcryptjs");
const cors = require("cors");

const app = express();
app.use(cors());
app.use(express.json());
app.use(express.static("public"));

const SECRET = "anime_secret_key";

const ROLES = {
  owner:100, co_owner:90, founder:80, co_founder:70, manager:60, admin:50, user:10
};

let users = [
  { username:"owner", password:bcrypt.hashSync("ownerpass",10), role:"owner", roleLevel:100 },
  { username:"coowner", password:bcrypt.hashSync("coownerpass",10), role:"co_owner", roleLevel:90 },
  { username:"founder", password:bcrypt.hashSync("founderpass",10), role:"founder", roleLevel:80 },
  { username:"cofounder", password:bcrypt.hashSync("cofounderpass",10), role:"co_founder", roleLevel:70 },
  { username:"manager", password:bcrypt.hashSync("managerpass",10), role:"manager", roleLevel:60 },
  { username:"admin1", password:bcrypt.hashSync("adminpass",10), role:"admin", roleLevel:50 },
];

let animeList = [];

function requireRole(level){
  return (req,res,next)=>{
    const token = req.headers.authorization;
    if(!token) return res.sendStatus(401);
    try{
      const data = jwt.verify(token, SECRET);
      if(data.roleLevel < level) return res.sendStatus(403);
      req.user = data;
      next();
    }catch{
      res.sendStatus(401);
    }
  };
}

app.post("/login",(req,res)=>{
  const {username,password} = req.body;
  const user = users.find(u=>u.username===username);
  if(!user || !bcrypt.compareSync(password,user.password))
    return res.status(401).json({error:"Invalid login"});

  const token = jwt.sign(user, SECRET);
  res.json({token, role:user.role, roleLevel:user.roleLevel});
});

app.get("/anime", requireRole(10),(req,res)=>res.json(animeList));

app.post("/anime", requireRole(50),(req,res)=>{
  animeList.push(req.body);
  res.json({success:true});
});

app.listen(3000,()=>console.log("Server running on http://localhost:3000"));
